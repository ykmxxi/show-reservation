package org.datarize.show_reservation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.datarize.show_reservation.application.request.RegisterUserRequest;
import org.datarize.show_reservation.application.response.UserResponse;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UserService.class)
@TestPropertySource(properties = {
    "spring.autoconfigure.exclude=org.redisson.spring.starter.RedissonAutoConfiguration,org.redisson.spring.starter.RedissonAutoConfigurationV2",
    "spring.datasource.url=jdbc:tc:mysql:8.0:///userservicetestdb",
    "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserServiceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @DisplayName("사용자를 등록한다.")
    @Test
    void registerUser() {
        // given
        RegisterUserRequest request = new RegisterUserRequest("user123", "홍길동", LocalDate.of(1990, 1, 15));

        // when
        UserResponse result = userService.registerUser(request);

        // then
        assertThat(result.id()).isNotNull();
    }

    @DisplayName("중복된 사용자 ID가 존재하면 사용자 등록에 실패한다.")
    @Test
    void registerUser_fail_when_userId_duplicated() {
        // given
        String userId = "testUserId";
        String name = "testName";
        LocalDate birthDate = LocalDate.now().minusDays(1L);
        userRepository.save(new User(userId, name, birthDate));

        // when & then
        assertThatThrownBy(() -> userService.registerUser(new RegisterUserRequest(userId, name, birthDate)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("이미 존재하는 사용자 ID 입니다.");
    }
}
