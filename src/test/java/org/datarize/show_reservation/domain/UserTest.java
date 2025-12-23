package org.datarize.show_reservation.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UserTest {

    @DisplayName("올바른 사용자 ID, 이름, 생년월일이 들어오면 사용자를 생성할 수 있다.")
    @Test
    void createSuccess() {
        // given
        String userId = "testUserId";
        String name = "testName";
        LocalDate birthDate = LocalDate.now();

        // when & then
        assertThatCode(() -> new User(userId, name, birthDate))
            .doesNotThrowAnyException();
    }

    @DisplayName("잘못된 사용자 ID가 들어오면 생성에 실패한다.")
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    @ParameterizedTest(name = "\"{0}\"")
    void createWithWrongUserId(String wrongUserId) {
        // given
        String name = "testName";
        LocalDate birthDate = LocalDate.now();

        // when & then
        assertThatThrownBy(() -> new User(wrongUserId, name, birthDate))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @DisplayName("잘못된 사용자 이름이 들어오면 생성에 실패한다.")
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    @ParameterizedTest(name = "\"{0}\"")
    void createWithWrongName(String wrongName) {
        // given
        String userId = "testUserId";
        LocalDate birthDate = LocalDate.now();

        // when & then
        assertThatThrownBy(() -> new User(userId, wrongName, birthDate))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @DisplayName("잘못된 생년월일이 들어오면 생성에 실패한다.")
    @Test
    void createWithWrongBirthDate() {
        // given
        String userId = "testUserId";
        String name = "testName";

        // when & then
        assertThatThrownBy(() -> new User(userId, name, null))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
