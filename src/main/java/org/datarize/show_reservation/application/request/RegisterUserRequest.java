package org.datarize.show_reservation.application.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record RegisterUserRequest(
    @NotBlank(message = "이름은 필수입니다.")
    String userId,

    @NotBlank(message = "이름은 필수입니다.")
    String name,

    @NotNull(message = "생년월일은 필수입니다.")
    @PastOrPresent(message = "생년월일은 미래 날짜일 수 없습니다.")
    LocalDate birthDate
) {
}
