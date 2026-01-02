package org.datarize.show_reservation.presentation;

import org.datarize.show_reservation.application.request.CreateReservationRequest;
import org.datarize.show_reservation.application.response.ReservationResponse;
import org.datarize.show_reservation.application.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/reservations")
@RestController
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
        @Valid @RequestBody final CreateReservationRequest request
    ) {
        ReservationResponse response = reservationService.createReservation(request);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> cancelReservation(@PathVariable final Long reservationId) {
        reservationService.cancelReservation(reservationId);

        return ResponseEntity.noContent().build();
    }
}
