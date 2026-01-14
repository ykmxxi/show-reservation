// package org.datarize.show_reservation.application;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.concurrent.CountDownLatch;
// import java.util.concurrent.ExecutorService;
// import java.util.concurrent.Executors;
// import java.util.concurrent.atomic.AtomicInteger;
//
// import org.datarize.show_reservation.application.request.HoldSeatRequest;
// import org.datarize.show_reservation.common.exception.LockAcquisitionFailedException;
// import org.datarize.show_reservation.common.exception.SeatAlreadyTakenException;
// import org.datarize.show_reservation.config.TestRedisConfiguration;
// import org.datarize.show_reservation.domain.Position;
// import org.datarize.show_reservation.domain.Seat;
// import org.datarize.show_reservation.domain.SeatGrade;
// import org.datarize.show_reservation.domain.SeatStatus;
// import org.datarize.show_reservation.domain.SeatType;
// import org.datarize.show_reservation.domain.Show;
// import org.datarize.show_reservation.domain.User;
// import org.datarize.show_reservation.domain.repository.SeatRepository;
// import org.datarize.show_reservation.domain.repository.ShowRepository;
// import org.datarize.show_reservation.domain.repository.UserRepository;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.context.annotation.Import;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.DynamicPropertyRegistry;
// import org.springframework.test.context.DynamicPropertySource;
// import org.springframework.transaction.annotation.Transactional;
// import org.testcontainers.containers.GenericContainer;
// import org.testcontainers.junit.jupiter.Container;
// import org.testcontainers.utility.DockerImageName;
//
// @ActiveProfiles("test")
// @SpringBootTest
// @Transactional
// @Import(TestRedisConfiguration.class)
// class SeatConcurrencyTest {
//
//     @Autowired
//     private SeatFacade seatFacade; // Changed to SeatFacade
//
//     @Autowired
//     private ShowRepository showRepository;
//
//     @Autowired
//     private SeatRepository seatRepository;
//
//     @Autowired
//     private UserRepository userRepository;
//
//     private Show show;
//     private Seat seat;
//
//     @Container
//     private static final GenericContainer<?> REDIS_CONTAINER =
//         new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
//             .withExposedPorts(6379);
//
//     @DynamicPropertySource
//     public static void setRedisProperties(DynamicPropertyRegistry registry) {
//         registry.add("spring.data.redis.address",
//             () -> "redis://" + REDIS_CONTAINER.getHost() + ":" + REDIS_CONTAINER.getMappedPort(6379));
//     }
//
//     @BeforeEach
//     void setUp() {
//         show = showRepository.save(new Show(
//             "레미제라블", 1,
//             LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
//             true, 150000, 120000, 90000, 60000
//         ));
//
//         seat = seatRepository.save(new Seat(
//             show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
//         ));
//     }
//
//     @DisplayName("동일 좌석에 대해 여러 사용자가 동시에 임시 배정을 요청하면 단 한 명만 성공한다")
//     @Test
//     void holdSeats_concurrency_only_one_succeeds() throws InterruptedException {
//         // given
//         int numberOfUsers = 10;
//         List<User> users = new ArrayList<>();
//         for (int i = 0; i < numberOfUsers; i++) {
//             users.add(userRepository.save(new User("user" + i, "사용자" + i, LocalDate.of(1990, 1, 1))));
//         }
//
//         ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
//         CountDownLatch latch = new CountDownLatch(numberOfUsers);
//
//         AtomicInteger successCount = new AtomicInteger(0);
//         AtomicInteger failCount = new AtomicInteger(0);
//
//         // when
//         for (User user : users) {
//             executorService.submit(() -> {
//                 try {
//                     HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));
//                     seatFacade.holdSeats(show.getId(), request);
//                     successCount.incrementAndGet();
//                 } catch (LockAcquisitionFailedException | SeatAlreadyTakenException e) {
//                     failCount.incrementAndGet();
//                 } finally {
//                     latch.countDown();
//                 }
//             });
//         }
//
//         latch.await();
//         executorService.shutdown();
//
//         // then
//         assertThat(successCount.get()).isEqualTo(1);
//         assertThat(failCount.get()).isEqualTo(numberOfUsers - 1);
//     }
//
//     @DisplayName("서로 다른 공연의 좌석에 대한 동시 임시 배정 요청은 모두 성공한다")
//     @Test
//     void holdSeats_for_different_shows_all_succeed() throws InterruptedException {
//         // given
//         int numberOfUsers = 5;
//         List<User> users = new ArrayList<>();
//         List<Show> shows = new ArrayList<>();
//         List<Seat> seats = new ArrayList<>();
//
//         for (int i = 0; i < numberOfUsers; i++) {
//             users.add(userRepository.save(new User("diff_user" + i, "사용자" + i, LocalDate.of(1990, 1, 1))));
//             Show newShow = showRepository.save(new Show(
//                 "뮤지컬-" + i, 1,
//                 LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
//                 true, 150000, 120000, 90000, 60000
//             ));
//             shows.add(newShow);
//             seats.add(seatRepository.save(new Seat(
//                 newShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE
//             )));
//         }
//
//         ExecutorService executorService = Executors.newFixedThreadPool(numberOfUsers);
//         CountDownLatch latch = new CountDownLatch(numberOfUsers);
//         AtomicInteger successCount = new AtomicInteger(0);
//
//         // when
//         for (int i = 0; i < numberOfUsers; i++) {
//             final int index = i;
//             executorService.submit(() -> {
//                 try {
//                     HoldSeatRequest request = new HoldSeatRequest(
//                         users.get(index).getUserId(),
//                         List.of(seats.get(index).getId())
//                     );
//                     seatFacade.holdSeats(shows.get(index).getId(), request);
//                     successCount.incrementAndGet();
//                 } catch (Exception e) {
//                     // 실패하면 안됨
//                 } finally {
//                     latch.countDown();
//                 }
//             });
//         }
//
//         latch.await();
//         executorService.shutdown();
//
//         // then
//         assertThat(successCount.get()).isEqualTo(numberOfUsers);
//     }
// }
