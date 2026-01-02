package org.datarize.show_reservation.presentation;

import java.util.List;

import org.datarize.show_reservation.application.SeatResponse;
import org.datarize.show_reservation.application.SeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/shows")
@RestController
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{showId}/seats")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable final Long showId) {
        List<SeatResponse> response = seatService.findSeatsByShowId(showId);

        return ResponseEntity.ok(response);
    }
}
