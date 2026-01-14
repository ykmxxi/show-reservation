package org.datarize.show_reservation.presentation;

import java.util.List;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.application.SeatFacade;
import org.datarize.show_reservation.application.SeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/shows")
@RestController
public class SeatController {

    private final SeatService seatService;
    private final SeatFacade seatFacade;

    @GetMapping("/{showId}/seats")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable final Long showId) {
        List<SeatResponse> response = seatService.findSeatsByShowId(showId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{showId}/seats/hold")
    public ResponseEntity<HoldSeatResponse> holdSeats(
        @PathVariable final Long showId,
        @Valid @RequestBody final HoldSeatRequest request
    ) {
        HoldSeatResponse response = seatFacade.holdSeats(showId, request);

        return ResponseEntity.ok(response);
    }
}
