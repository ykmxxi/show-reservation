// package org.datarize.show_reservation.presentation;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.List;
//
// import org.datarize.show_reservation.application.request.CreateReservationRequest;
// import org.datarize.show_reservation.application.response.ReservationResponse;
// import org.datarize.show_reservation.config.TestRedisConfiguration;
// import org.datarize.show_reservation.domain.CardCompany;
// import org.datarize.show_reservation.domain.Position;
// import org.datarize.show_reservation.domain.Reservation;
// import org.datarize.show_reservation.domain.Seat;
// import org.datarize.show_reservation.domain.SeatGrade;
// import org.datarize.show_reservation.domain.SeatStatus;
// import org.datarize.show_reservation.domain.SeatType;
// import org.datarize.show_reservation.domain.Show;
// import org.datarize.show_reservation.domain.User;
// import org.datarize.show_reservation.domain.repository.ReservationRepository;
// import org.datarize.show_reservation.domain.repository.SeatRepository;
// import org.datarize.show_reservation.domain.repository.ShowRepository;
// import org.datarize.show_reservation.domain.repository.UserRepository;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.context.annotation.Import;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.MediaType;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.DynamicPropertyRegistry;
// import org.springframework.test.context.DynamicPropertySource;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.transaction.annotation.Transactional;
// import org.testcontainers.containers.GenericContainer;
// import org.testcontainers.junit.jupiter.Container;
// import org.testcontainers.utility.DockerImageName;
//
// import io.restassured.module.mockmvc.RestAssuredMockMvc;
// import io.restassured.module.mockmvc.response.MockMvcResponse;
// import io.restassured.response.ExtractableResponse;
//
// @ActiveProfiles("test")
// @AutoConfigureMockMvc
// @Transactional
// @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
// @Import(TestRedisConfiguration.class)
// class ReservationControllerTest {
//
//     @Autowired
//     private MockMvc mockMvc;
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
//     @Autowired
//     private ReservationRepository reservationRepository;
//
//     private Show show;
//     private User user;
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
//         RestAssuredMockMvc.mockMvc(mockMvc);
//
//         show = showRepository.save(new Show(
//             "레미제라블", 1,
//             LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
//             true, 150000, 120000, 90000, 60000
//         ));
//
//         user = userRepository.save(new User("user123", "홍길동", LocalDate.of(1990, 1, 15)));
//     }
//
//     @DisplayName("예약을 확정한다.")
//     @Test
//     void createReservation() {
//         // given
//         Seat seat1 = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat1.hold(user);
//         seatRepository.save(seat1);
//
//         Seat seat2 = new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat2.hold(user);
//         seatRepository.save(seat2);
//
//         CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.SHINHAN);
//
//         // when
//         ReservationResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .statusCode(HttpStatus.CREATED.value())
//             .extract()
//             .body()
//             .as(ReservationResponse.class);
//
//         // then
//         assertThat(result.reservationId()).isNotNull();
//         assertThat(result.seats()).hasSize(2);
//         assertThat(result.priceInfo().originalPrice()).isEqualTo(300000);
//     }
//
//     @DisplayName("조조 할인이 적용된다.")
//     @Test
//     void createReservation_with_early_bird_discount() {
//         // given
//         Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat.hold(user);
//         seatRepository.save(seat);
//
//         CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.OTHER);
//
//         // when
//         ReservationResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .statusCode(HttpStatus.CREATED.value())
//             .extract()
//             .body()
//             .as(ReservationResponse.class);
//
//         // then
//         assertThat(result.priceInfo().earlyBirdDiscount()).isEqualTo(15000); // 150000 * 10%
//     }
//
//     @DisplayName("청소년 할인이 적용된다.")
//     @Test
//     void createReservation_with_youth_discount() {
//         // given
//         User youthUser = userRepository.save(new User("youth123", "김청소년", LocalDate.of(2010, 1, 1)));
//
//         Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat.hold(youthUser);
//         seatRepository.save(seat);
//
//         CreateReservationRequest request = new CreateReservationRequest(youthUser.getUserId(), show.getId(), CardCompany.OTHER);
//
//         // when
//         ReservationResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .statusCode(HttpStatus.CREATED.value())
//             .extract()
//             .body()
//             .as(ReservationResponse.class);
//
//         // then
//         assertThat(result.priceInfo().youthDiscount()).isEqualTo(30000); // 150000 * 20%
//     }
//
//     @DisplayName("카드사 할인이 적용된다.")
//     @Test
//     void createReservation_with_card_discount() {
//         // given
//         Show noEarlyBirdShow = showRepository.save(new Show(
//             "오페라의유령", 2,
//             LocalDate.of(2026, 12, 25), LocalTime.of(17, 0),
//             false, 170000, 140000, 110000, 80000
//         ));
//
//         Seat seat = new Seat(noEarlyBirdShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat.hold(user);
//         seatRepository.save(seat);
//
//         CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), noEarlyBirdShow.getId(), CardCompany.KB);
//
//         // when
//         ReservationResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .statusCode(HttpStatus.CREATED.value())
//             .extract()
//             .body()
//             .as(ReservationResponse.class);
//
//         // then
//         assertThat(result.priceInfo().cardDiscount()).isEqualTo(8500); // 170000 * 5%
//     }
//
//     @DisplayName("임시 배정된 좌석이 없으면 예약에 실패한다.")
//     @Test
//     void createReservation_fail_when_no_held_seats() {
//         // given
//         CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.SHINHAN);
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("존재하지 않는 사용자는 예약에 실패한다.")
//     @Test
//     void createReservation_fail_when_user_not_exists() {
//         // given
//         CreateReservationRequest request = new CreateReservationRequest("nonexistent", show.getId(), CardCompany.SHINHAN);
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/reservations")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("예약을 취소한다.")
//     @Test
//     void cancelReservation() {
//         // given
//         Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));
//
//         Reservation reservation = reservationRepository.save(new Reservation(
//             user, show, List.of(seat),
//             150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
//         ));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .delete("/api/reservations/{reservationId}", reservation.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.NO_CONTENT.value());
//     }
//
//     @DisplayName("존재하지 않는 예약은 취소할 수 없다.")
//     @Test
//     void cancelReservation_fail_when_not_exists() {
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .delete("/api/reservations/{reservationId}", 9999L)
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("공연이 시작된 후에는 예약을 취소할 수 없다.")
//     @Test
//     void cancelReservation_fail_when_show_started() {
//         // given
//         Show pastShow = showRepository.save(new Show(
//             "과거공연", 1,
//             LocalDate.of(2020, 1, 1), LocalTime.of(10, 0),
//             true, 150000, 120000, 90000, 60000
//         ));
//
//         Seat seat = seatRepository.save(new Seat(pastShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));
//
//         Reservation reservation = reservationRepository.save(new Reservation(
//             user, pastShow, List.of(seat),
//             150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
//         ));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .delete("/api/reservations/{reservationId}", reservation.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
// }
