package org.datarize.show_reservation.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.common.exception.ErrorCode;
import org.datarize.show_reservation.common.exception.SeatAlreadyTakenException;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class SeatService {

    private static final int HOLD_EXPIRATION_MINUTES = 5;
    private static final int COUPLE_SEAT_FIRST_COLUMN = 19;
    private static final int COUPLE_SEAT_SECOND_COLUMN = 20;

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<SeatResponse> findSeatsByShowId(final Long showId) {
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        return seatRepository.findAllByShow(show).stream()
            .map(SeatResponse::from)
            .toList();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public HoldSeatResponse holdSeats(final Long showId, final HoldSeatRequest request) {
        User user = userRepository.findByUserId(request.userId())
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        List<Long> sortedSeatIds = request.seatIds().stream().sorted().toList();
        List<Seat> seatsToHold = seatRepository.findAllById(sortedSeatIds);

        if (seatsToHold.size() != sortedSeatIds.size()) {
            throw new IllegalArgumentException("존재하지 않는 좌석이 포함되어 있습니다.");
        }

        for (Seat seat : seatsToHold) {
            if (!seat.isAvailable()) {
                throw new SeatAlreadyTakenException(ErrorCode.SEAT_ALREADY_TAKEN);
            }
        }

        validateSeatsForShow(seatsToHold, show);
        validateCoupleSeats(seatsToHold);

        releaseExistingHolds(show, user);

        for (Seat seat : seatsToHold) {
            seat.hold(user);
        }

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(HOLD_EXPIRATION_MINUTES);

        List<HoldSeatResponse.HeldSeatInfo> heldSeatInfos = seatsToHold.stream()
            .map(seat -> new HoldSeatResponse.HeldSeatInfo(
                seat.getId(),
                seat.getPosition().getRow(),
                seat.getPosition().getColumn(),
                seat.getGrade().name(),
                seat.getType().name(),
                seat.getPrice()
            ))
            .toList();

        return new HoldSeatResponse(heldSeatInfos, expiresAt);
    }

    private void validateSeatsForShow(final List<Seat> seats, final Show show) {
        boolean allBelongToShow = seats.stream()
            .allMatch(seat -> seat.getShow().getId().equals(show.getId()));

        if (!allBelongToShow) {
            throw new IllegalArgumentException("해당 공연의 좌석이 아닙니다.");
        }
    }

    private void validateCoupleSeats(final List<Seat> seats) {
        Map<Integer, List<Seat>> coupleSeatsGroupedByRow = seats.stream()
            .filter(Seat::isCoupleSeat)
            .collect(Collectors.groupingBy(seat -> seat.getPosition().getRow()));

        for (Map.Entry<Integer, List<Seat>> entry : coupleSeatsGroupedByRow.entrySet()) {
            List<Seat> coupleSeatsInRow = entry.getValue();

            if (coupleSeatsInRow.size() != 2) {
                throw new IllegalArgumentException("커플석은 2석을 함께 선택해야 합니다.");
            }

            boolean hasColumn19 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_FIRST_COLUMN);
            boolean hasColumn20 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_SECOND_COLUMN);

            if (!hasColumn19 || !hasColumn20) {
                throw new IllegalArgumentException("커플석은 19열과 20열을 함께 선택해야 합니다.");
            }
        }
    }

    private void releaseExistingHolds(final Show show, final User user) {
        List<Seat> existingHeldSeats = seatRepository.findAllByShowAndStatusAndHeldBy(
            show, SeatStatus.HELD, user);

        for (Seat seat : existingHeldSeats) {
            if (!seat.isHoldExpired()) {
                seat.releaseHold();
            }
        }
    }
}
