// package org.datarize.show_reservation.presentation;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.List;
//
// import org.datarize.show_reservation.application.request.HoldSeatRequest;
// import org.datarize.show_reservation.application.response.HoldSeatResponse;
// import org.datarize.show_reservation.application.response.SeatResponse;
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
// class SeatControllerTest {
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
//     @DisplayName("좌석 조회를 한다.")
//     @Test
//     void getSeats() {
//         // given
//         seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//         seatRepository.save(new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//
//         // when
//         List<SeatResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .get("/api/shows/{showId}/seats", show.getId())
//             .then()
//             .statusCode(HttpStatus.OK.value())
//             .extract()
//             .body()
//             .jsonPath()
//             .getList(".", SeatResponse.class);
//
//         // then
//         assertThat(result).hasSize(2);
//         assertThat(result.get(0).status()).isEqualTo(SeatStatus.AVAILABLE);
//     }
//
//     @DisplayName("존재하지 않는 공연의 좌석 조회 시 실패한다.")
//     @Test
//     void getSeats_fail_when_show_not_exists() {
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .get("/api/shows/{showId}/seats", 9999L)
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("좌석 임시 배정을 한다.")
//     @Test
//     void holdSeats() {
//         // given
//         Seat seat1 = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//         Seat seat2 = seatRepository.save(new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat1.getId(), seat2.getId()));
//
//         // when
//         HoldSeatResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .statusCode(HttpStatus.OK.value())
//             .extract()
//             .body()
//             .as(HoldSeatResponse.class);
//
//         // then
//         assertThat(result.heldSeats()).hasSize(2);
//         assertThat(result.expiresAt()).isNotNull();
//     }
//
//     @DisplayName("커플석은 2석을 함께 선택해야 한다.")
//     @Test
//     void holdSeats_fail_when_couple_seat_not_pair() {
//         // given
//         Seat coupleSeat = seatRepository.save(new Seat(show, new Position(1, 19), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));
//
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(coupleSeat.getId()));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("커플석은 19열과 20열을 함께 선택하면 성공한다.")
//     @Test
//     void holdSeats_success_when_couple_seat_pair() {
//         // given
//         Seat coupleSeat1 = seatRepository.save(new Seat(show, new Position(1, 19), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));
//         Seat coupleSeat2 = seatRepository.save(new Seat(show, new Position(1, 20), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));
//
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(coupleSeat1.getId(), coupleSeat2.getId()));
//
//         // when
//         HoldSeatResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .statusCode(HttpStatus.OK.value())
//             .extract()
//             .body()
//             .as(HoldSeatResponse.class);
//
//         // then
//         assertThat(result.heldSeats()).hasSize(2);
//     }
//
//     @DisplayName("최대 5개까지만 임시 배정할 수 있다.")
//     @Test
//     void holdSeats_fail_when_exceed_max_seats() {
//         // given
//         List<Long> seatIds = new java.util.ArrayList<>();
//         for (int i = 1; i <= 6; i++) {
//             Seat seat = seatRepository.save(new Seat(show, new Position(1, i), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//             seatIds.add(seat.getId());
//         }
//
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), seatIds);
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("이미 임시 배정된 좌석은 선택할 수 없다.")
//     @Test
//     void holdSeats_fail_when_seat_already_held() {
//         // given
//         User otherUser = userRepository.save(new User("other123", "김철수", LocalDate.of(1990, 1, 15)));
//
//         Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
//         seat.hold(otherUser);
//         seatRepository.save(seat);
//
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("존재하지 않는 사용자는 임시 배정할 수 없다.")
//     @Test
//     void holdSeats_fail_when_user_not_exists() {
//         // given
//         Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
//
//         HoldSeatRequest request = new HoldSeatRequest("nonexistent", List.of(seat.getId()));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/shows/{showId}/seats/hold", show.getId())
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
// }
