package org.datarize.show_reservation.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.domain.Position;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatGrade;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.SeatType;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 좌석 임시 배정 동시성 테스트
 *
 * 요구사항:
 * - 동일 좌석에 대해 여러 사용자가 동시에 임시 배정을 요청할 경우, 단 한 명만 성공해야 합니다.
 *
 * 현재 동시성 제어 방식:
 * 1. 비관적 락 (PESSIMISTIC_WRITE): findAllByIdWithLock() 메서드로 좌석 조회 시 행 잠금
 * 2. DB UNIQUE 제약: reservation_seat.seat_id에 UNIQUE 제약으로 중복 예약 방지
 */
@ActiveProfiles("test")
@SpringBootTest
class SeatConcurrencyTest {

    @Autowired
    private SeatService seatService;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    private Show show;
    private Seat seat;

    @BeforeEach
    void setUp() {
        show = showRepository.save(new Show(
            "레미제라블", 1,
            LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
            true, 150000, 120000, 90000, 60000
        ));

        seat = seatRepository.save(new Seat(
            show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
        ));
    }

    @DisplayName("동일 좌석에 대해 여러 사용자가 동시에 임시 배정을 요청하면 단 한 명만 성공한다")
    @Test
    void holdSeats_concurrency_only_one_succeeds() throws InterruptedException {
        // given
        int numberOfUsers = 10;
        List<User> users = new ArrayList<>();
        for (int i = 0; i < numberOfUsers; i++) {
            users.add(userRepository.save(new User("user" + i, "사용자" + i, LocalDate.of(1990, 1, 1))));
        }

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch startLatch = new CountDownLatch(1); // 동시 시작을 위한 래치
        CountDownLatch endLatch = new CountDownLatch(numberOfUsers); // 모든 스레드 완료 대기

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // when
        for (User user : users) {
            executorService.submit(() -> {
                try {
                    startLatch.await(); // 모든 스레드가 동시에 시작하도록 대기

                    HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));
                    seatService.holdSeats(show.getId(), request);

                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // 모든 스레드 동시 시작
        endLatch.await(); // 모든 스레드 완료 대기
        executorService.shutdown();

        // then
        assertThat(successCount.get()).isEqualTo(1); // 단 한 명만 성공
        assertThat(failCount.get()).isEqualTo(numberOfUsers - 1); // 나머지는 실패
    }

    @DisplayName("동일 사용자가 동시에 여러 좌석을 임시 배정 요청해도 정상 처리된다")
    @Test
    void holdSeats_same_user_different_seats_concurrency() throws InterruptedException {
        // given
        User user = userRepository.save(new User("testuser", "테스트유저", LocalDate.of(1990, 1, 1)));

        List<Seat> seats = new ArrayList<>();
        for (int i = 2; i <= 5; i++) {
            seats.add(seatRepository.save(new Seat(
                show, new Position(1, i), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
            )));
        }

        int numberOfRequests = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfRequests);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfRequests);

        AtomicInteger successCount = new AtomicInteger(0);

        // when - 각 요청은 서로 다른 좌석을 요청
        for (int i = 0; i < numberOfRequests; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    startLatch.await();

                    if (index < seats.size()) {
                        HoldSeatRequest request = new HoldSeatRequest(
                            user.getUserId(),
                            List.of(seats.get(index).getId())
                        );
                        seatService.holdSeats(show.getId(), request);
                        successCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    // 이전 hold가 해제되면서 일부는 성공할 수 있음
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        endLatch.await();
        executorService.shutdown();

        // then - 동일 사용자의 연속 요청은 이전 hold를 해제하므로 마지막 요청만 유효
        // 최소 1회 이상 성공해야 함
        assertThat(successCount.get()).isGreaterThanOrEqualTo(1);
    }

    @DisplayName("서로 다른 좌석에 대한 동시 임시 배정 요청은 모두 성공한다")
    @Test
    void holdSeats_different_seats_all_succeed() throws InterruptedException {
        // given
        int numberOfUsers = 5;
        List<User> users = new ArrayList<>();
        List<Seat> seats = new ArrayList<>();

        for (int i = 0; i < numberOfUsers; i++) {
            users.add(userRepository.save(new User("diffuser" + i, "사용자" + i, LocalDate.of(1990, 1, 1))));
            seats.add(seatRepository.save(new Seat(
                show, new Position(2, i + 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
            )));
        }

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfUsers);

        AtomicInteger successCount = new AtomicInteger(0);

        // when - 각 사용자가 서로 다른 좌석을 요청
        for (int i = 0; i < numberOfUsers; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    startLatch.await();

                    HoldSeatRequest request = new HoldSeatRequest(
                        users.get(index).getUserId(),
                        List.of(seats.get(index).getId())
                    );
                    seatService.holdSeats(show.getId(), request);

                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // 실패
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        endLatch.await();
        executorService.shutdown();

        // then - 서로 다른 좌석이므로 모두 성공
        assertThat(successCount.get()).isEqualTo(numberOfUsers);
    }
}
