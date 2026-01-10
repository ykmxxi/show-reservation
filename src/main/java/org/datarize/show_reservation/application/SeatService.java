package org.datarize.show_reservation.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

/**
 * 좌석 서비스
 *
 * [대기열 시스템 관련 참고사항]
 * 대규모 트래픽 상황에서 예약 페이지 진입 인원을 제한하고 대기열을 운영하려면
 * 코드 레벨이 아닌 별도 인프라가 필요합니다:
 *
 * 1. Redis 기반 대기열: 분산 환경에서 대기 순번 관리 (ZSET 활용)
 * 2. 메시지 큐 (Kafka/RabbitMQ): 요청을 순차적으로 처리
 * 3. API Gateway Rate Limiting: 초당 요청 수 제한
 * 4. WebSocket/SSE: 실시간 대기 순번 업데이트
 *
 * 코드 레벨에서는 단일 서버 기준 Semaphore로 동시 처리 수를 제한할 수 있으나,
 * 서버 재시작 시 상태가 초기화되고 분산 환경에서는 동작하지 않습니다.
 */
@RequiredArgsConstructor
@Service
public class SeatService {

    private static final int HOLD_EXPIRATION_MINUTES = 5;
    private static final int COUPLE_SEAT_FIRST_COLUMN = 19;
    private static final int COUPLE_SEAT_SECOND_COLUMN = 20;

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    /**
     * 좌석 조회
     *
     * [좌석 조회와 임시 배정 사이의 경쟁 조건 (Race Condition)]
     * 조회 시점에는 AVAILABLE 상태였던 좌석이 임시 배정 요청 시점에는
     * 다른 사용자가 먼저 점유했을 수 있습니다.
     *
     * 이것은 "문제"가 아니라 모든 예매 시스템의 "정상 동작"
     * - 인터파크, YES24 등 실제 예매 시스템도 동일하게 동작
     * - 조회 시점에 락을 걸면 다른 사용자가 좌석 현황을 볼 수 없음
     * - 임시 배정 실패 시 "이미 선택된 좌석입니다" 메시지 후 재선택 유도
     *
     * 실시간 좌석 상태 동기화가 필요하다면 WebSocket/SSE를 통해
     * 좌석 상태 변경 시 클라이언트에 push하는 방식을 고려
     */
    @Transactional(readOnly = true)
    public List<SeatResponse> findSeatsByShowId(final Long showId) {
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        return seatRepository.findAllByShow(show).stream()
            .map(SeatResponse::from)
            .toList();
    }

    /**
     * 좌석 임시 배정
     *
     * [Gap Lock 방지 전략]
     * MySQL REPEATABLE READ 격리 수준에서 비관적 락(SELECT ... FOR UPDATE) 사용 시,
     * 존재하지 않는 ID를 조회하면 해당 위치에 Gap Lock이 걸립니다.
     *
     * 예: ID [1, 2, 999999]를 조회할 때 999999가 존재하지 않으면
     * → 해당 범위에 Gap Lock 발생 → 다른 트랜잭션의 INSERT 차단
     *
     * 해결책: 락 없이 먼저 조회하여 존재하는 ID만 필터링한 후 락 조회
     * 1단계: findAllById()로 존재 여부 확인 (락 없음)
     * 2단계: 존재하는 ID만으로 findAllByIdWithLock() 호출 (Gap Lock 방지)
     */
    @Transactional
    public HoldSeatResponse holdSeats(final Long showId, final HoldSeatRequest request) {
        User user = userRepository.findByUserId(request.userId())
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        // 데드락 방지: seatIds를 오름차순 정렬하여 락 획득 순서 보장
        List<Long> sortedSeatIds = request.seatIds().stream()
            .sorted()
            .toList();

        /*
         * [Gap Lock 방지]
         * 락 없이 먼저 조회하여 존재하지 않는 ID를 사전에 걸러냅니다.
         * 이렇게 하면 findAllByIdWithLock()에는 실제 존재하는 ID만 전달되어
         * Gap Lock이 발생하지 않습니다.
         */
        List<Seat> existingSeats = seatRepository.findAllById(sortedSeatIds);
        if (existingSeats.size() != sortedSeatIds.size()) {
            throw new IllegalArgumentException("존재하지 않는 좌석이 포함되어 있습니다.");
        }

        // 존재가 확인된 ID만으로 비관적 락 조회
        List<Long> existingIds = existingSeats.stream()
            .map(Seat::getId)
            .sorted()
            .toList();

        // 영속성 컨텍스트에서 좌석 엔티티 분리: 비관적 락 조회 시 DB에서 최신 상태를 가져오도록 함
        existingSeats.forEach(entityManager::detach);

        List<Seat> seatsToHold = seatRepository.findAllByIdWithLock(existingIds);

        validateSeatsForShow(seatsToHold, show);
        validateCoupleSeats(seatsToHold);
        validateSeatsAvailable(seatsToHold, user);

        releaseExistingHolds(show, user);

        for (Seat seat : seatsToHold) {
            seat.hold(user);
        }

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(HOLD_EXPIRATION_MINUTES);

        List<HoldSeatResponse.HeldSeatInfo> heldSeatInfos = seatsToHold.stream()
            .map(seat -> new HoldSeatResponse.HeldSeatInfo(
                seat.getId(),
                seat.getPosition().getRow(),
                seat.getPosition().getColumn(),
                seat.getGrade().name(),
                seat.getType().name(),
                seat.getPrice()
            ))
            .toList();

        return new HoldSeatResponse(heldSeatInfos, expiresAt);
    }

    private void validateSeatsForShow(final List<Seat> seats, final Show show) {
        boolean allBelongToShow = seats.stream()
            .allMatch(seat -> seat.getShow().getId().equals(show.getId()));

        if (!allBelongToShow) {
            throw new IllegalArgumentException("해당 공연의 좌석이 아닙니다.");
        }
    }

    private void validateCoupleSeats(final List<Seat> seats) {
        Map<Integer, List<Seat>> coupleSeatsGroupedByRow = seats.stream()
            .filter(Seat::isCoupleSeat)
            .collect(Collectors.groupingBy(seat -> seat.getPosition().getRow()));

        for (Map.Entry<Integer, List<Seat>> entry : coupleSeatsGroupedByRow.entrySet()) {
            List<Seat> coupleSeatsInRow = entry.getValue();

            if (coupleSeatsInRow.size() != 2) {
                throw new IllegalArgumentException("커플석은 2석을 함께 선택해야 합니다.");
            }

            boolean hasColumn19 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_FIRST_COLUMN);
            boolean hasColumn20 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_SECOND_COLUMN);

            if (!hasColumn19 || !hasColumn20) {
                throw new IllegalArgumentException("커플석은 19열과 20열을 함께 선택해야 합니다.");
            }
        }
    }

    private void validateSeatsAvailable(final List<Seat> seats, final User user) {
        for (Seat seat : seats) {
            if (!seat.isAvailable() && !seat.isHeldBy(user)) {
                throw new IllegalArgumentException("이미 선택된 좌석이 있습니다.");
            }
        }
    }

    private void releaseExistingHolds(final Show show, final User user) {
        List<Seat> existingHeldSeats = seatRepository.findAllByShowAndStatusAndHeldBy(
            show, SeatStatus.HELD, user);

        for (Seat seat : existingHeldSeats) {
            if (!seat.isHoldExpired()) {
                seat.releaseHold();
            }
        }
    }
}
