package org.datarize.show_reservation.application;

import java.util.List;

import org.datarize.show_reservation.application.request.CreateReservationRequest;
import org.datarize.show_reservation.application.response.ReservationResponse;
import org.datarize.show_reservation.domain.DiscountCalculator;
import org.datarize.show_reservation.domain.Reservation;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.ReservationRepository;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ReservationService {

    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ReservationResponse createReservation(final CreateReservationRequest request) {
        User user = userRepository.findByUserId(request.userId())
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Show show = showRepository.findById(request.showId())
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        List<Seat> heldSeats = seatRepository.findAllByShowAndStatusAndHeldBy(
            show, SeatStatus.HELD, user);

        validateHeldSeats(heldSeats, user);

        int originalPrice = calculateOriginalPrice(heldSeats);

        DiscountCalculator calculator = new DiscountCalculator(
            originalPrice,
            show.isEarlyBirdDiscount(),
            user.isYouth(show.getDate()),
            request.cardCompany().isPartnerCard()
        );

        for (Seat seat : heldSeats) {
            seat.reserve(user);
        }

        Reservation reservation = new Reservation(
            user,
            show,
            heldSeats,
            originalPrice,
            calculator.getEarlyBirdDiscountAmount(),
            calculator.getYouthDiscountAmount(),
            calculator.getCardDiscountAmount(),
            calculator.getFinalPrice(),
            request.cardCompany()
        );

        Reservation savedReservation = reservationRepository.save(reservation);

        return ReservationResponse.from(savedReservation);
    }

    private void validateHeldSeats(final List<Seat> heldSeats, final User user) {
        if (heldSeats.isEmpty()) {
            throw new IllegalArgumentException("임시 배정된 좌석이 없습니다.");
        }

        for (Seat seat : heldSeats) {
            if (seat.isHoldExpired()) {
                throw new IllegalArgumentException("임시 배정이 만료된 좌석이 있습니다.");
            }
            if (!seat.isHeldBy(user)) {
                throw new IllegalArgumentException("본인이 임시 배정한 좌석만 예약할 수 있습니다.");
            }
        }
    }

    private int calculateOriginalPrice(final List<Seat> seats) {
        return seats.stream()
            .mapToInt(Seat::getPrice)
            .sum();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findReservationsByUserId(final String userId) {
        User user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return reservationRepository.findAllByUser(user).stream()
            .map(ReservationResponse::from)
            .toList();
    }

    @Transactional
    public void cancelReservation(final Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 예약입니다."));

        reservation.cancel();
        reservationRepository.delete(reservation);
    }
}
