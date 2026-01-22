package org.datarize.show_reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.datarize.show_reservation.support.IntegrationTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManager;

/**
 * Lock-Transaction 순서가 동시성에 미치는 영향을 보여주는 학습 테스트
 *
 * <pre>
 * 올바른 순서:
 *   Lock 획득 → 트랜잭션 시작 → 작업 → 트랜잭션 커밋 → Lock 해제
 *
 * 잘못된 순서 (문제 발생):
 *   트랜잭션 시작 → Lock 획득 → 작업 → Lock 해제 → 트랜잭션 커밋
 *                                       ↓
 *                             다른 스레드가 Lock 획득 후
 *                             아직 커밋되지 않은 데이터를 읽음 (Lost Update)
 * </pre>
 */
class LockTxOrderTest extends IntegrationTestSupport {

    private static final Logger log = LoggerFactory.getLogger(LockTxOrderTest.class);
    private static final String LOCK_KEY = "LOCK:learning_test:counter:";

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private TransactionTemplate txTemplate;
    private Long counterId;

    @BeforeEach
    void setUp() {
        txTemplate = new TransactionTemplate(transactionManager);
        txTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        // 테스트용 테이블 생성
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS learning_test_counter (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    value INT NOT NULL DEFAULT 0
                )
            """);

        // 초기 카운터 생성
        jdbcTemplate.update("INSERT INTO learning_test_counter (value) VALUES (0)");
        counterId = jdbcTemplate.queryForObject("SELECT MAX(id) FROM learning_test_counter", Long.class);

        log.info("=== 테스트 시작: Counter ID={}, 초기값=0 ===", counterId);
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM learning_test_counter WHERE id = " + counterId);
    }

    @DisplayName("올바른 순서 (Lock → TX → 작업 → Commit → Unlock): 데이터 손실 없음")
    @Test
    void correctOrder_LockThenTransaction_noDataLoss() throws InterruptedException {
        // given
        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);

        log.info("\n========================================");
        log.info("테스트: 올바른 순서 (Lock → TX → Commit → Unlock)");
        log.info("기대 결과: 최종 값 = {} (데이터 손실 없음)", threadCount);
        log.info("========================================\n");

        // when
        for (int i = 0; i < threadCount; i++) {
            final String threadName = "Thread-" + (char)('A' + i);
            executor.submit(() -> {
                Thread.currentThread().setName(threadName);
                try {
                    startLatch.await();
                    incrementWithCorrectOrder();
                } catch (Exception e) {
                    log.error("[{}] 예외 발생: {}", threadName, e.getMessage(), e);
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // 모든 스레드 동시 시작
        endLatch.await();
        executor.shutdown();

        // then
        int finalValue = jdbcTemplate.queryForObject(
            "SELECT value FROM learning_test_counter WHERE id = ?", Integer.class, counterId);

        log.info("\n========================================");
        log.info("결과: 최종 카운터 값 = {}", finalValue);
        log.info("========================================\n");

        assertThat(finalValue)
            .as("올바른 순서에서는 모든 증가가 반영되어야 함")
            .isEqualTo(threadCount);
    }

    @DisplayName("잘못된 순서 (TX → Lock → 작업 → Unlock → Commit): 데이터 손실 발생")
    @Test
    void wrongOrder_TransactionThenLock_dataLoss() throws InterruptedException {
        // given
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch threadALockedLatch = new CountDownLatch(1);  // A가 락 획득 완료
        CountDownLatch threadAUnlockedLatch = new CountDownLatch(1); // A가 언락 완료 (커밋 전)
        CountDownLatch threadBReadLatch = new CountDownLatch(1);     // B가 읽기 완료
        CountDownLatch endLatch = new CountDownLatch(2);

        log.info("\n========================================");
        log.info("테스트: 잘못된 순서 (TX → Lock → Unlock → Commit)");
        log.info("기대 결과: 최종 값 = 1 (데이터 손실 발생!)");
        log.info("========================================\n");

        // Thread A: TX 시작 → Lock → 작업 → Unlock → (B가 읽을 때까지 대기) → Commit
        executor.submit(() -> {
            Thread.currentThread().setName("Thread-A");
            try {
                incrementWithWrongOrder_ThreadA(threadALockedLatch, threadAUnlockedLatch, threadBReadLatch);
            } catch (Exception e) {
                log.error("[Thread-A] 예외 발생: {}", e.getMessage(), e);
            } finally {
                endLatch.countDown();
            }
        });

        // Thread B: TX 시작 → (A가 언락할 때까지 대기) → Lock → 읽기(Stale!) → 작업 → Unlock → Commit
        executor.submit(() -> {
            Thread.currentThread().setName("Thread-B");
            try {
                incrementWithWrongOrder_ThreadB(threadALockedLatch, threadAUnlockedLatch, threadBReadLatch);
            } catch (Exception e) {
                log.error("[Thread-B] 예외 발생: {}", e.getMessage(), e);
            } finally {
                endLatch.countDown();
            }
        });

        endLatch.await();
        executor.shutdown();

        // then
        int finalValue = jdbcTemplate.queryForObject(
            "SELECT value FROM learning_test_counter WHERE id = ?", Integer.class, counterId);

        log.info("\n========================================");
        log.info("결과: 최종 카운터 값 = {}", finalValue);
        log.info("예상: 2가 되어야 하지만, 잘못된 순서로 인해 1이 됨 (Lost Update!)");
        log.info("========================================\n");

        assertThat(finalValue)
            .as("잘못된 순서로 인해 데이터 손실이 발생해야 함 (Lost Update)")
            .isEqualTo(1);
    }

    /**
     * 올바른 순서: Lock → TX → 작업 → Commit → Unlock
     */
    private void incrementWithCorrectOrder() {
        String threadName = Thread.currentThread().getName();
        RLock lock = redissonClient.getLock(LOCK_KEY + counterId);

        log.info("[{}] Lock 획득 시도...", threadName);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                log.info("[{}] ✓ Lock 획득", threadName);
                try {
                    txTemplate.executeWithoutResult(status -> {
                        log.info("[{}] ✓ 트랜잭션 시작", threadName);

                        // 1차 캐시 클리어 후 DB에서 직접 읽기
                        entityManager.clear();
                        int currentValue = jdbcTemplate.queryForObject(
                            "SELECT value FROM learning_test_counter WHERE id = ?", Integer.class, counterId);
                        log.info("[{}] READ: value = {}", threadName, currentValue);

                        int newValue = currentValue + 1;
                        jdbcTemplate.update(
                            "UPDATE learning_test_counter SET value = ? WHERE id = ?", newValue, counterId);
                        log.info("[{}] WRITE: value = {}", threadName, newValue);

                        log.info("[{}] ✓ 트랜잭션 커밋", threadName);
                    });
                } finally {
                    lock.unlock();
                    log.info("[{}] ✓ Lock 해제", threadName);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[{}] Lock 대기 중 인터럽트", threadName);
        }
    }

    /**
     * 잘못된 순서 - Thread A: TX 시작 → Lock → 작업 → Unlock → (대기) → Commit
     */
    private void incrementWithWrongOrder_ThreadA(
        CountDownLatch threadALockedLatch,
        CountDownLatch threadAUnlockedLatch,
        CountDownLatch threadBReadLatch
    ) throws InterruptedException {
        String threadName = Thread.currentThread().getName();
        RLock lock = redissonClient.getLock(LOCK_KEY + counterId);

        txTemplate.executeWithoutResult(status -> {
            log.info("[{}] ✓ 트랜잭션 시작 (Lock 획득 전!)", threadName);

            try {
                log.info("[{}] Lock 획득 시도...", threadName);
                if (lock.tryLock(10, TimeUnit.SECONDS)) {
                    log.info("[{}] ✓ Lock 획득", threadName);
                    threadALockedLatch.countDown();

                    try {
                        entityManager.clear();
                        int currentValue = jdbcTemplate.queryForObject(
                            "SELECT value FROM learning_test_counter WHERE id = ?", Integer.class, counterId);
                        log.info("[{}] READ: value = {}", threadName, currentValue);

                        int newValue = currentValue + 1;
                        jdbcTemplate.update(
                            "UPDATE learning_test_counter SET value = ? WHERE id = ?", newValue, counterId);
                        log.info("[{}] WRITE: value = {}", threadName, newValue);
                    } finally {
                        lock.unlock();
                        log.info("[{}] ✓ Lock 해제 (아직 커밋 안됨!)", threadName);
                        threadAUnlockedLatch.countDown();
                    }

                    // B가 읽기를 완료할 때까지 대기 (커밋 지연)
                    log.info("[{}] Thread B가 읽기 완료할 때까지 대기 중...", threadName);
                    threadBReadLatch.await();
                    Thread.sleep(50); // B가 확실히 stale read를 하도록 약간 대기
                    log.info("[{}] ✓ 트랜잭션 커밋 (이제야 커밋!)", threadName);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * 잘못된 순서 - Thread B: TX 시작 → Lock 대기 → Lock → 읽기 → 작업 → Unlock → Commit
     */
    private void incrementWithWrongOrder_ThreadB(
        CountDownLatch threadALockedLatch,
        CountDownLatch threadAUnlockedLatch,
        CountDownLatch threadBReadLatch
    ) throws InterruptedException {
        String threadName = Thread.currentThread().getName();
        RLock lock = redissonClient.getLock(LOCK_KEY + counterId);

        // A가 먼저 락을 획득하도록 잠시 대기
        threadALockedLatch.await();

        txTemplate.executeWithoutResult(status -> {
            log.info("[{}] ✓ 트랜잭션 시작 (Lock 획득 전!)", threadName);

            try {
                // A가 락을 해제할 때까지 대기
                log.info("[{}] Thread A가 Lock 해제할 때까지 대기 중...", threadName);
                threadAUnlockedLatch.await();

                log.info("[{}] Lock 획득 시도...", threadName);
                if (lock.tryLock(10, TimeUnit.SECONDS)) {
                    log.info("[{}] ✓ Lock 획득", threadName);

                    try {
                        entityManager.clear();
                        // A가 아직 커밋하지 않았으므로 stale data를 읽음!
                        int currentValue = jdbcTemplate.queryForObject(
                            "SELECT value FROM learning_test_counter WHERE id = ?", Integer.class, counterId);
                        log.info("[{}] READ: value = {} (⚠️ Stale Read! A는 아직 커밋 안함)", threadName, currentValue);
                        threadBReadLatch.countDown(); // A에게 읽기 완료 알림

                        int newValue = currentValue + 1;
                        jdbcTemplate.update(
                            "UPDATE learning_test_counter SET value = ? WHERE id = ?", newValue, counterId);
                        log.info("[{}] WRITE: value = {} (Lost Update 발생!)", threadName, newValue);
                    } finally {
                        lock.unlock();
                        log.info("[{}] ✓ Lock 해제", threadName);
                    }

                    log.info("[{}] ✓ 트랜잭션 커밋", threadName);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
