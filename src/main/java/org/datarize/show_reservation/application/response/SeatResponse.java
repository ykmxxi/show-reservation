package org.datarize.show_reservation.application.response;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatGrade;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.SeatType;

public record SeatResponse(
    Long id,
    int row,
    int column,
    SeatGrade grade,
    SeatType type,
    SeatStatus status,
    int price
) {

    public static SeatResponse from(final Seat seat) {
        return new SeatResponse(
            seat.getId(),
            seat.getPosition().getRow(),
            seat.getPosition().getColumn(),
            seat.getGrade(),
            seat.getType(),
            seat.getStatus(),
            seat.getPrice()
        );
    }
}
