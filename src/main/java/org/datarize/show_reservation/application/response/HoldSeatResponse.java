package org.datarize.show_reservation.application.response;

import java.time.LocalDateTime;
import java.util.List;

public record HoldSeatResponse(
    List<HeldSeatInfo> heldSeats,
    LocalDateTime expiresAt
) {

    public record HeldSeatInfo(
        Long seatId,
        int row,
        int column,
        String grade,
        String type,
        int price
    ) {
    }
}
