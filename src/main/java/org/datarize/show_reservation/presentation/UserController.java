package org.datarize.show_reservation.presentation;

import java.util.List;

import org.datarize.show_reservation.application.request.RegisterUserRequest;
import org.datarize.show_reservation.application.response.ReservationResponse;
import org.datarize.show_reservation.application.ReservationService;
import org.datarize.show_reservation.application.response.UserResponse;
import org.datarize.show_reservation.application.UserService;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/users")
@RestController
public class UserController {

    private final UserService userService;
    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<UserResponse> register(@Valid @RequestBody final RegisterUserRequest request) {
        UserResponse response = userService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
    }

    @GetMapping("/{userId}/reservations")
    public ResponseEntity<List<ReservationResponse>> getReservations(@PathVariable final String userId) {
        List<ReservationResponse> response = reservationService.findReservationsByUserId(userId);

        return ResponseEntity.ok(response);
    }
}
