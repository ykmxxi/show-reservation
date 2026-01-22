package org.datarize.show_reservation.application;

import org.datarize.show_reservation.aop.DistributedLock;
import org.datarize.show_reservation.aop.RateLimited;
import org.datarize.show_reservation.aop.WaitingRoom;
import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SeatFacade {
    private final SeatService seatService;
    private final WaitingRoomService waitingRoomService;

    @WaitingRoom
    @RateLimited(keyExpression = "#request.userId")
    @DistributedLock(key = "#request.seatIds")
    public HoldSeatResponse holdSeats(final Long showId, final HoldSeatRequest request) {
        HoldSeatResponse response = seatService.holdSeats(showId, request);
        waitingRoomService.completeAndRemove(showId, request.userId());
        return response;
    }
}