package org.datarize.show_reservation.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.common.exception.LockAcquisitionFailedException;
import org.datarize.show_reservation.common.exception.SeatAlreadyTakenException;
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
import org.datarize.show_reservation.infrastructure.jpa.SeatJpaRepository;
import org.datarize.show_reservation.infrastructure.jpa.ShowJpaRepository;
import org.datarize.show_reservation.infrastructure.jpa.UserJpaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@ActiveProfiles("test")
@SpringBootTest
@Testcontainers
class SeatConcurrencyTest {

    @Autowired
    private SeatFacade seatFacade; // Changed to SeatFacade

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SeatJpaRepository seatJpaRepository;

    @Autowired
    private ShowJpaRepository showJpaRepository;

    @Autowired
    private UserJpaRepository userJpaRepository;

    private Show show;
    private Seat seat;

    @Container
    private static final GenericContainer<?> REDIS_CONTAINER =
        new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    public static void setRedisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", REDIS_CONTAINER::getHost);
        registry.add("spring.data.redis.port", () -> REDIS_CONTAINER.getMappedPort(6379));
    }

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

    @AfterEach
    void tearDown() {
        seatJpaRepository.deleteAllInBatch();
        userJpaRepository.deleteAllInBatch();
        showJpaRepository.deleteAllInBatch();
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
        CountDownLatch latch = new CountDownLatch(numberOfUsers);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // when
        for (User user : users) {
            executorService.submit(() -> {
                try {
                    HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));
                    seatFacade.holdSeats(show.getId(), request);
                    successCount.incrementAndGet();
                } catch (LockAcquisitionFailedException | SeatAlreadyTakenException e) {
                    failCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();

        // then
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failCount.get()).isEqualTo(numberOfUsers - 1);
    }

    @DisplayName("서로 다른 공연의 좌석에 대한 동시 임시 배정 요청은 모두 성공한다")
    @Test
    void holdSeats_for_different_shows_all_succeed() throws InterruptedException {
        // given
        int numberOfUsers = 5;
        List<User> users = new ArrayList<>();
        List<Show> shows = new ArrayList<>();
        List<Seat> seats = new ArrayList<>();

        for (int i = 0; i < numberOfUsers; i++) {
            users.add(userRepository.save(new User("diff_user" + i, "사용자" + i, LocalDate.of(1990, 1, 1))));
            Show newShow = showRepository.save(new Show(
                "뮤지컬-" + i, 1,
                LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
                true, 150000, 120000, 90000, 60000
            ));
            shows.add(newShow);
            seats.add(seatRepository.save(new Seat(
                newShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
            )));
        }

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch latch = new CountDownLatch(numberOfUsers);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        List<Exception> exceptions = java.util.Collections.synchronizedList(new ArrayList<>());

        // when
        for (int i = 0; i < numberOfUsers; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    HoldSeatRequest request = new HoldSeatRequest(
                        users.get(index).getUserId(),
                        List.of(seats.get(index).getId())
                    );
                    seatFacade.holdSeats(shows.get(index).getId(), request);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();

        // then
        if (!exceptions.isEmpty()) {
            exceptions.forEach(Exception::printStackTrace);
        }
        assertThat(failCount.get()).as("Unexpected failures").isEqualTo(0);
        assertThat(successCount.get()).isEqualTo(numberOfUsers);
    }

    @DisplayName("같은 공연의 서로 다른 좌석에 대한 동시 임시 배정 요청은 모두 성공한다")
    @Test
    void holdSeats_for_different_seats_same_show_all_succeed() throws InterruptedException {
        // given
        int numberOfUsers = 5;
        List<User> users = new ArrayList<>();
        List<Seat> seats = new ArrayList<>();

        // 같은 공연에 여러 좌석 생성
        for (int i = 0; i < numberOfUsers; i++) {
            users.add(userRepository.save(new User(
                "multi_seat_user" + i, "사용자" + i, LocalDate.of(1990, 1, 1)
            )));
            seats.add(seatRepository.save(new Seat(
                show,  // @BeforeEach에서 생성된 동일 공연
                new Position(2, i + 1),  // 다른 위치의 좌석
                SeatGrade.VIP,
                SeatType.REGULAR,
                SeatStatus.AVAILABLE
            )));
        }

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch startLatch = new CountDownLatch(1);  // 동시 시작 보장
        CountDownLatch endLatch = new CountDownLatch(numberOfUsers);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());

        // when
        for (int i = 0; i < numberOfUsers; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    startLatch.await();  // 모든 스레드가 동시에 시작
                    HoldSeatRequest request = new HoldSeatRequest(
                        users.get(index).getUserId(),
                        List.of(seats.get(index).getId())  // 각자 다른 좌석
                    );
                    seatFacade.holdSeats(show.getId(), request);  // 같은 공연
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    exceptions.add(e);
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();  // 동시 시작
        endLatch.await();
        executorService.shutdown();

        // then
        if (!exceptions.isEmpty()) {
            exceptions.forEach(Exception::printStackTrace);
        }
        assertThat(failCount.get()).as("서로 다른 좌석이므로 실패 없어야 함").isEqualTo(0);
        assertThat(successCount.get()).isEqualTo(numberOfUsers);
    }
}
