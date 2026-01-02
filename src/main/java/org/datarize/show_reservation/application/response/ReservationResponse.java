package org.datarize.show_reservation.application.response;

import java.time.LocalDateTime;
import java.util.List;

import org.datarize.show_reservation.domain.Reservation;

public record ReservationResponse(
    Long reservationId,
    String showTitle,
    int showRound,
    List<ReservedSeatInfo> seats,
    PriceInfo priceInfo,
    LocalDateTime reservedAt
) {

    public static ReservationResponse from(final Reservation reservation) {
        List<ReservedSeatInfo> seatInfos = reservation.getSeats().stream()
            .map(seat -> new ReservedSeatInfo(
                seat.getId(),
                seat.getPosition().getRow(),
                seat.getPosition().getColumn(),
                seat.getGrade().name(),
                seat.getType().name()
            ))
            .toList();

        PriceInfo priceInfo = new PriceInfo(
            reservation.getOriginalPrice(),
            reservation.getEarlyBirdDiscountAmount(),
            reservation.getYouthDiscountAmount(),
            reservation.getCardDiscountAmount(),
            reservation.getFinalPrice()
        );

        return new ReservationResponse(
            reservation.getId(),
            reservation.getShow().getTitle(),
            reservation.getShow().getRound(),
            seatInfos,
            priceInfo,
            reservation.getReservedAt()
        );
    }

    public record ReservedSeatInfo(
        Long seatId,
        int row,
        int column,
        String grade,
        String type
    ) {
    }

    public record PriceInfo(
        int originalPrice,
        int earlyBirdDiscount,
        int youthDiscount,
        int cardDiscount,
        int finalPrice
    ) {
    }
}
