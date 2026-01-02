package org.datarize.show_reservation.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.datarize.show_reservation.application.RegisterUserRequest;
import org.datarize.show_reservation.application.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import io.restassured.module.mockmvc.response.MockMvcResponse;
import io.restassured.response.ExtractableResponse;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(mockMvc);
    }

    @DisplayName("사용자 등록을 한다.")
    @Test
    void registerUser() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", LocalDate.of(1990, 1, 15));

        // when
        UserResponse result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .statusCode(HttpStatus.CREATED.value())
            .extract()
            .body()
            .as(UserResponse.class);

        // then
        assertThat(result.id()).isNotNull();
    }

    @DisplayName("userId가 빈 문자열이면 사용자 등록에 실패한다.")
    @Test
    void registerUser_fail_when_userId_is_blank() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("", "홍길동", LocalDate.of(1990, 1, 15));

        // when
        ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .extract();

        // then
        assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @DisplayName("이름이 빈 문자열이면 사용자 등록에 실패한다.")
    @Test
    void registerUser_fail_when_name_is_blank() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("user123", "", LocalDate.of(1990, 1, 15));

        // when
        ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .extract();

        // then
        assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @DisplayName("생년월일이 null이면 사용자 등록에 실패한다.")
    @Test
    void registerUser_fail_when_birthDate_is_null() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", null);

        // when
        ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .extract();

        // then
        assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @DisplayName("생년월일이 미래 날짜이면 사용자 등록에 실패한다.")
    @Test
    void registerUser_fail_when_birthDate_is_future() {
        // given
        LocalDate futureDate = LocalDate.now().plusDays(1);
        RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", futureDate);

        // when
        ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .extract();

        // then
        assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @DisplayName("이미 존재하는 userId로 등록하면 실패한다.")
    @Test
    void registerUser_fail_when_userId_already_exists() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", LocalDate.of(1990, 1, 15));

        RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .statusCode(HttpStatus.CREATED.value());

        // when
        ExtractableResponse<MockMvcResponse> result = RestAssuredMockMvc.given()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(request)
            .when()
            .post("/api/users")
            .then()
            .extract();

        // then
        assertThat(result.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}
