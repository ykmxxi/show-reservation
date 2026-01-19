package org.datarize.show_reservation.application;

import lombok.RequiredArgsConstructor;
import org.datarize.show_reservation.aop.DistributedLock;
import org.datarize.show_reservation.aop.RateLimited;
import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeatFacade {
    private final SeatService seatService;

    @RateLimited(keyExpression = "#request.userId")
    @DistributedLock(key = "#request.seatIds")
    public HoldSeatResponse holdSeats(final Long showId, final HoldSeatRequest request) {
        return seatService.holdSeats(showId, request);
    }
}