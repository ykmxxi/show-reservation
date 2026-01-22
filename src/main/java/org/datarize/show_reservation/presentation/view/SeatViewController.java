package org.datarize.show_reservation.presentation.view;

import java.util.List;

import org.datarize.show_reservation.application.SeatService;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.application.response.ShowResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/shows/{showId}/seats")
@RequiredArgsConstructor
public class SeatViewController {

    private final ShowViewService showViewService;
    private final SeatService seatService;

    @GetMapping
    public String seatMap(
            @PathVariable Long showId,
            HttpSession session,
            Model model
    ) {
        String userId = (String) session.getAttribute("userId");
        ShowResponse show = showViewService.findShowById(showId);
        List<SeatResponse> seats = seatService.findSeatsByShowId(showId);

        model.addAttribute("show", show);
        model.addAttribute("seats", seats);
        model.addAttribute("userId", userId);

        return "seat/map";
    }
}
