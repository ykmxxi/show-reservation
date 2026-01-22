package org.datarize.show_reservation.presentation.view;

import org.datarize.show_reservation.application.WaitingRoomService;
import org.datarize.show_reservation.application.response.QueueStatusResponse;
import org.datarize.show_reservation.application.response.ShowResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/shows/{showId}/queue")
@RequiredArgsConstructor
public class QueueViewController {

    private final ShowViewService showViewService;
    private final WaitingRoomService waitingRoomService;

    @GetMapping
    public String enterQueue(
            @PathVariable Long showId,
            HttpSession session,
            Model model
    ) {
        String userId = (String) session.getAttribute("userId");
        ShowResponse show = showViewService.findShowById(showId);

        QueueStatusResponse queueStatus = waitingRoomService.enterQueue(showId, userId);

        model.addAttribute("show", show);
        model.addAttribute("queueStatus", queueStatus);

        return "queue/waiting";
    }
}
