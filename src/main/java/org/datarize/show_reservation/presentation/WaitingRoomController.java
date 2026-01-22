package org.datarize.show_reservation.presentation;

import org.datarize.show_reservation.application.WaitingRoomService;
import org.datarize.show_reservation.application.response.QueueStatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shows/{showId}/queue")
@RequiredArgsConstructor
public class WaitingRoomController {

    private final WaitingRoomService waitingRoomService;

    @PostMapping("/enter")
    public ResponseEntity<QueueStatusResponse> enterQueue(
        @PathVariable Long showId,
        @RequestParam String userId
    ) {
        QueueStatusResponse response = waitingRoomService.enterQueue(showId, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<QueueStatusResponse> getStatus(
        @PathVariable Long showId,
        @RequestParam String userId
    ) {
        QueueStatusResponse response = waitingRoomService.getQueueStatus(showId, userId);
        return ResponseEntity.ok(response);
    }
}
