package org.datarize.show_reservation.application;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

import org.datarize.show_reservation.application.response.QueueStatusResponse;
import org.datarize.show_reservation.common.exception.ErrorCode;
import org.datarize.show_reservation.common.exception.NotInQueueException;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class WaitingRoomService {

    private static final String WAITING_QUEUE_PREFIX = "WAITING_QUEUE:show:";
    private static final String ACTIVE_USERS_PREFIX = "ACTIVE_USERS:show:";
    private static final String ACTIVE_SHOWS_KEY = "ACTIVE_SHOWS";

    // Metric names
    private static final String METRIC_ENTER_TOTAL = "waiting_room_enter_total";
    private static final String METRIC_ENTER_DURATION = "waiting_room_enter_duration_seconds";
    private static final String METRIC_QUEUE_SIZE = "waiting_room_queue_size";
    private static final String METRIC_ACTIVE_USERS = "waiting_room_active_users";
    private static final String METRIC_PROMOTION_TOTAL = "waiting_room_promotion_total";
    private static final String METRIC_STATUS_CHECK_TOTAL = "waiting_room_status_check_total";

    // Tag names
    private static final String TAG_SHOW_ID = "show_id";
    private static final String TAG_RESULT = "result";
    private static final String RESULT_ACTIVE_IMMEDIATE = "active_immediate";
    private static final String RESULT_ACTIVE_EXISTING = "active_existing";
    private static final String RESULT_WAITING_NEW = "waiting_new";
    private static final String RESULT_WAITING_EXISTING = "waiting_existing";

    private final RedissonClient redissonClient;
    private final MeterRegistry meterRegistry;

    @Value("${waiting-room.max-active-users:100}")
    private int maxActiveUsers;

    @Value("${waiting-room.active-ttl-seconds:300}")
    private int activeTtlSeconds;

    @Value("${waiting-room.estimated-process-time:30}")
    private int estimatedProcessTime;

    @Value("${waiting-room.promotion-batch-size:10}")
    private int promotionBatchSize;

    public QueueStatusResponse enterQueue(Long showId, String userId) {
        long startTime = System.nanoTime();
        String showIdStr = String.valueOf(showId);
        String result = null;

        try {
            RSet<String> activeUsers = getActiveUsers(showId);
            RScoredSortedSet<String> waitingQueue = getWaitingQueue(showId);

            // 이미 활성 상태인지 확인
            if (activeUsers.contains(userId)) {
                refreshActiveUserTtl(showId);
                result = RESULT_ACTIVE_EXISTING;
                return QueueStatusResponse.active();
            }

            // 이미 대기 중인지 확인
            Integer existingRank = waitingQueue.rank(userId);
            if (existingRank != null) {
                int position = existingRank + 1;
                result = RESULT_WAITING_EXISTING;
                return QueueStatusResponse.waiting(position, calculateEstimatedWait(position));
            }

            // 활성 슬롯에 여유가 있으면 바로 활성화
            if (activeUsers.size() < maxActiveUsers) {
                activeUsers.add(userId);
                activeUsers.expire(Duration.ofSeconds(activeTtlSeconds));
                trackActiveShow(showId);
                result = RESULT_ACTIVE_IMMEDIATE;
                return QueueStatusResponse.active();
            }

            // 대기열에 추가
            waitingQueue.add(System.currentTimeMillis(), userId);
            trackActiveShow(showId);
            int rank = waitingQueue.rank(userId) + 1;
            result = RESULT_WAITING_NEW;
            return QueueStatusResponse.waiting(rank, calculateEstimatedWait(rank));
        } finally {
            recordEnterMetrics(showIdStr, result, System.nanoTime() - startTime);
            recordQueueGauges(showId);
        }
    }

    public QueueStatusResponse getQueueStatus(Long showId, String userId) {
        String showIdStr = String.valueOf(showId);
        recordStatusCheck(showIdStr);

        RSet<String> activeUsers = getActiveUsers(showId);

        // 활성 상태인지 확인
        if (activeUsers.contains(userId)) {
            return QueueStatusResponse.active();
        }

        // 대기열에서 순번 확인
        RScoredSortedSet<String> waitingQueue = getWaitingQueue(showId);
        Integer rank = waitingQueue.rank(userId);

        if (rank != null) {
            int position = rank + 1;
            return QueueStatusResponse.waiting(position, calculateEstimatedWait(position));
        }

        // 대기열에도 없고 활성 상태도 아님
        throw new NotInQueueException(ErrorCode.NOT_IN_QUEUE);
    }

    public void validateActiveUser(Long showId, String userId) {
        RSet<String> activeUsers = getActiveUsers(showId);
        if (!activeUsers.contains(userId)) {
            throw new NotInQueueException(ErrorCode.NOT_IN_QUEUE);
        }
    }

    public void completeAndRemove(Long showId, String userId) {
        getActiveUsers(showId).remove(userId);
        getWaitingQueue(showId).remove(userId);
        log.debug("User {} removed from queue for show {}", userId, showId);
    }

    @Scheduled(fixedDelayString = "${waiting-room.promotion-interval-ms:1000}")
    public void promoteNextUsers() {
        RSet<Long> activeShows = redissonClient.getSet(ACTIVE_SHOWS_KEY);

        for (Long showId : activeShows) {
            try {
                promoteUsersForShow(showId);
            } catch (Exception e) {
                log.error("Failed to promote users for show {}", showId, e);
            }
        }
    }

    private void promoteUsersForShow(Long showId) {
        RSet<String> activeUsers = getActiveUsers(showId);
        RScoredSortedSet<String> waitingQueue = getWaitingQueue(showId);

        int currentActive = activeUsers.size();
        int availableSlots = maxActiveUsers - currentActive;

        if (availableSlots <= 0 || waitingQueue.isEmpty()) {
            recordQueueGauges(showId);
            return;
        }

        int toPromote = Math.min(availableSlots, promotionBatchSize);
        Collection<String> usersToPromote = waitingQueue.pollFirst(toPromote);

        String showIdStr = String.valueOf(showId);
        int promotedCount = 0;
        for (String userId : usersToPromote) {
            activeUsers.add(userId);
            promotedCount++;
            log.info("User {} promoted to active for show {}", userId, showId);
        }

        // Record promotion metrics
        if (promotedCount > 0) {
            recordPromotion(showIdStr, promotedCount);
        }

        if (!activeUsers.isEmpty()) {
            activeUsers.expire(Duration.ofSeconds(activeTtlSeconds));
        }

        // 대기열이 비었으면 활성 공연 목록에서 제거
        if (waitingQueue.isEmpty() && activeUsers.isEmpty()) {
            redissonClient.<Long>getSet(ACTIVE_SHOWS_KEY).remove(showId);
        }

        recordQueueGauges(showId);
    }

    private RScoredSortedSet<String> getWaitingQueue(Long showId) {
        return redissonClient.getScoredSortedSet(WAITING_QUEUE_PREFIX + showId);
    }

    private RSet<String> getActiveUsers(Long showId) {
        return redissonClient.getSet(ACTIVE_USERS_PREFIX + showId);
    }

    private void trackActiveShow(Long showId) {
        redissonClient.<Long>getSet(ACTIVE_SHOWS_KEY).add(showId);
    }

    private void refreshActiveUserTtl(Long showId) {
        getActiveUsers(showId).expire(Duration.ofSeconds(activeTtlSeconds));
    }

    private int calculateEstimatedWait(int position) {
        // 배치 단위로 승격되므로 배치 수 기준으로 계산
        int batchesAhead = (position - 1) / promotionBatchSize + 1;
        return batchesAhead * estimatedProcessTime;
    }

    // ============================================================================
    // Metric Recording Methods
    // ============================================================================

    private void recordEnterMetrics(String showId, String result, long durationNanos) {
        if (result != null) {
            meterRegistry.counter(METRIC_ENTER_TOTAL, TAG_SHOW_ID, showId, TAG_RESULT, result).increment();
        }

        Timer.builder(METRIC_ENTER_DURATION)
            .tag(TAG_SHOW_ID, showId)
            .publishPercentileHistogram(true)
            .register(meterRegistry)
            .record(durationNanos, TimeUnit.NANOSECONDS);
    }

    private void recordStatusCheck(String showId) {
        meterRegistry.counter(METRIC_STATUS_CHECK_TOTAL, TAG_SHOW_ID, showId).increment();
    }

    private void recordPromotion(String showId, int count) {
        meterRegistry.counter(METRIC_PROMOTION_TOTAL, TAG_SHOW_ID, showId).increment(count);
    }

    private void recordQueueGauges(Long showId) {
        String showIdStr = String.valueOf(showId);

        // Register gauges if not already registered (gauges are idempotent)
        meterRegistry.gauge(METRIC_QUEUE_SIZE,
            java.util.List.of(io.micrometer.core.instrument.Tag.of(TAG_SHOW_ID, showIdStr)),
            this,
            service -> service.getWaitingQueue(showId).size());

        meterRegistry.gauge(METRIC_ACTIVE_USERS,
            java.util.List.of(io.micrometer.core.instrument.Tag.of(TAG_SHOW_ID, showIdStr)),
            this,
            service -> service.getActiveUsers(showId).size());
    }
}
