package org.datarize.show_reservation.presentation.view;

import java.util.List;

import org.datarize.show_reservation.application.response.ShowResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/shows")
@RequiredArgsConstructor
public class ShowViewController {

    private final ShowViewService showViewService;

    @GetMapping
    public String listShows(Model model) {
        List<ShowResponse> shows = showViewService.findAllShows();
        model.addAttribute("shows", shows);
        return "show/list";
    }
}
