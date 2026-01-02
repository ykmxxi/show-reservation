package org.datarize.show_reservation.application.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record HoldSeatRequest(
    @NotBlank(message = "사용자 ID는 필수입니다.")
    String userId,

    @NotEmpty(message = "좌석을 선택해주세요.")
    @Size(max = 5, message = "최대 5개까지 임시 배정할 수 있습니다.")
    List<Long> seatIds
) {
}
