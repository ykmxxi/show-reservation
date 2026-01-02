package org.datarize.show_reservation.application.request;

import org.datarize.show_reservation.domain.CardCompany;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(
    @NotBlank(message = "사용자 ID는 필수입니다.")
    String userId,

    @NotNull(message = "공연 ID는 필수입니다.")
    Long showId,

    @NotNull(message = "카드사 정보는 필수입니다.")
    CardCompany cardCompany
) {
}
