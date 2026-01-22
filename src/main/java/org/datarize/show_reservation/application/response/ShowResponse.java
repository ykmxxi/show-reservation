package org.datarize.show_reservation.application.response;

import java.time.LocalDate;
import java.time.LocalTime;

import org.datarize.show_reservation.domain.Show;

public record ShowResponse(
        Long id,
        String title,
        int round,
        LocalDate date,
        LocalTime time,
        boolean earlyBirdDiscount,
        int vipPrice,
        int rPrice,
        int sPrice,
        int aPrice
) {

    public static ShowResponse from(final Show show) {
        return new ShowResponse(
                show.getId(),
                show.getTitle(),
                show.getRound(),
                show.getDate(),
                show.getTime(),
                show.isEarlyBirdDiscount(),
                show.getVipPrice(),
                show.getRPrice(),
                show.getSPrice(),
                show.getAPrice()
        );
    }
}
