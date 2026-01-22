package org.datarize.show_reservation.presentation.view;

import java.util.List;

import org.datarize.show_reservation.application.response.ShowResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeViewController {

    private final ShowViewService showViewService;

    @GetMapping("/")
    public String home(Model model) {
        List<ShowResponse> shows = showViewService.findAllShows();
        model.addAttribute("shows", shows);
        return "home";
    }
}
