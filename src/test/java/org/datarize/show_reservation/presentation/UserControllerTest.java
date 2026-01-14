// package org.datarize.show_reservation.presentation;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.List;
//
// import org.datarize.show_reservation.application.request.RegisterUserRequest;
// import org.datarize.show_reservation.application.response.ReservationResponse;
// import org.datarize.show_reservation.application.response.UserResponse;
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
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.transaction.annotation.Transactional;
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
// class UserControllerTest {
//
//     @Autowired
//     private MockMvc mockMvc;
//
//     @BeforeEach
//     void setUp() {
//         RestAssuredMockMvc.mockMvc(mockMvc);
//     }
//
//     @DisplayName("사용자 등록을 한다.")
//     @Test
//     void registerUser() {
//         // given
//         RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", LocalDate.of(1990, 1, 15));
//
//         // when
//         UserResponse result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .statusCode(HttpStatus.CREATED.value())
//             .extract()
//             .body()
//             .as(UserResponse.class);
//
//         // then
//         assertThat(result.id()).isNotNull();
//     }
//
//     @DisplayName("userId가 빈 문자열이면 사용자 등록에 실패한다.")
//     @Test
//     void registerUser_fail_when_userId_is_blank() {
//         // given
//         RegisterUserRequest request = new RegisterUserRequest("", "홍길동", LocalDate.of(1990, 1, 15));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("이름이 빈 문자열이면 사용자 등록에 실패한다.")
//     @Test
//     void registerUser_fail_when_name_is_blank() {
//         // given
//         RegisterUserRequest request = new RegisterUserRequest("user123", "", LocalDate.of(1990, 1, 15));
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("생년월일이 null이면 사용자 등록에 실패한다.")
//     @Test
//     void registerUser_fail_when_birthDate_is_null() {
//         // given
//         RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", null);
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("생년월일이 미래 날짜이면 사용자 등록에 실패한다.")
//     @Test
//     void registerUser_fail_when_birthDate_is_future() {
//         // given
//         LocalDate futureDate = LocalDate.now().plusDays(1);
//         RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", futureDate);
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("이미 존재하는 userId로 등록하면 실패한다.")
//     @Test
//     void registerUser_fail_when_userId_already_exists() {
//         // given
//         RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", LocalDate.of(1990, 1, 15));
//
//         RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .statusCode(HttpStatus.CREATED.value());
//
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .contentType(MediaType.APPLICATION_JSON_VALUE)
//             .body(request)
//             .when()
//             .post("/api/users")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
//
//     @DisplayName("내 예약 목록을 조회한다.")
//     @Test
//     void getReservations() {
//         // given
//         User user = userRepository.save(new User("user123", "홍길동", LocalDate.of(1990, 1, 15)));
//
//         Show show = showRepository.save(new Show(
//             "레미제라블", 1,
//             LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
//             true, 150000, 120000, 90000, 60000
//         ));
//
//         Seat seat = seatRepository.save(
//             new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));
//
//         reservationRepository.save(new Reservation(
//             user, show, List.of(seat),
//             150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
//         ));
//
//         // when
//         List<ReservationResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .get("/api/users/{userId}/reservations", user.getUserId())
//             .then()
//             .statusCode(HttpStatus.OK.value())
//             .extract()
//             .body()
//             .jsonPath()
//             .getList(".", ReservationResponse.class);
//
//         // then
//         assertThat(result).hasSize(1);
//         assertThat(result.get(0).showTitle()).isEqualTo("레미제라블");
//     }
//
//     @DisplayName("예약이 없으면 빈 목록을 반환한다.")
//     @Test
//     void getReservations_empty() {
//         // given
//         User user = userRepository.save(new User("user123", "홍길동", LocalDate.of(1990, 1, 15)));
//
//         // when
//         List<ReservationResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .get("/api/users/{userId}/reservations", user.getUserId())
//             .then()
//             .statusCode(HttpStatus.OK.value())
//             .extract()
//             .body()
//             .jsonPath()
//             .getList(".", ReservationResponse.class);
//
//         // then
//         assertThat(result).isEmpty();
//     }
//
//     @DisplayName("존재하지 않는 사용자의 예약 조회 시 실패한다.")
//     @Test
//     void getReservations_fail_when_user_not_exists() {
//         // when
//         ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
//             .when()
//             .get("/api/users/{userId}/reservations", "nonexistent")
//             .then()
//             .extract();
//
//         // then
//         assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//     }
// }
