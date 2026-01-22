package org.datarize.show_reservation.presentation.view;

import java.util.List;

import org.datarize.show_reservation.application.ReservationService;
import org.datarize.show_reservation.application.SeatService;
import org.datarize.show_reservation.application.response.ReservationResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.application.response.ShowResponse;
import org.datarize.show_reservation.domain.CardCompany;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ReservationViewController {

    private final ShowViewService showViewService;
    private final SeatService seatService;
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    @GetMapping("/shows/{showId}/checkout")
    public String checkout(
            @PathVariable Long showId,
            HttpSession session,
            Model model
    ) {
        String userId = (String) session.getAttribute("userId");
        ShowResponse show = showViewService.findShowById(showId);

        List<SeatResponse> allSeats = seatService.findSeatsByShowId(showId);
        List<SeatResponse> heldSeats = allSeats.stream()
                .filter(seat -> seat.status() == SeatStatus.HELD)
                .toList();

        int originalPrice = heldSeats.stream()
                .mapToInt(SeatResponse::price)
                .sum();

        boolean isYouth = userRepository.findByUserId(userId)
                .map(user -> user.isYouth(show.date()))
                .orElse(false);

        model.addAttribute("show", show);
        model.addAttribute("heldSeats", heldSeats);
        model.addAttribute("originalPrice", originalPrice);
        model.addAttribute("isYouth", isYouth);
        model.addAttribute("cardCompanies", CardCompany.values());

        return "reservation/checkout";
    }

    @PostMapping("/shows/{showId}/checkout")
    public String createReservation(
            @PathVariable Long showId,
            @RequestParam CardCompany cardCompany,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        String userId = (String) session.getAttribute("userId");

        try {
            ReservationResponse reservation = reservationService.createReservation(
                    new org.datarize.show_reservation.application.request.CreateReservationRequest(
                            userId,
                            showId,
                            cardCompany
                    )
            );
            return "redirect:/reservations/" + reservation.reservationId() + "/complete";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/shows/" + showId + "/checkout";
        }
    }

    @GetMapping("/reservations/{reservationId}/complete")
    public String complete(
            @PathVariable Long reservationId,
            HttpSession session,
            Model model
    ) {
        String userId = (String) session.getAttribute("userId");
        List<ReservationResponse> reservations = reservationService.findReservationsByUserId(userId);

        ReservationResponse reservation = reservations.stream()
                .filter(r -> r.reservationId().equals(reservationId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("예약 정보를 찾을 수 없습니다."));

        model.addAttribute("reservation", reservation);

        return "reservation/complete";
    }

    @GetMapping("/my/reservations")
    public String myReservations(
            HttpSession session,
            Model model
    ) {
        String userId = (String) session.getAttribute("userId");
        List<ReservationResponse> reservations = reservationService.findReservationsByUserId(userId);

        model.addAttribute("reservations", reservations);

        return "reservation/list";
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    public String cancelReservation(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            reservationService.cancelReservation(reservationId);
            redirectAttributes.addFlashAttribute("success", "예약이 취소되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my/reservations";
    }
}
