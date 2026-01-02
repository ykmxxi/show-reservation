package org.datarize.show_reservation.application;

import java.util.List;

import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class SeatService {

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;

    @Transactional(readOnly = true)
    public List<SeatResponse> findSeatsByShowId(final Long showId) {
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        return seatRepository.findAllByShow(show).stream()
            .map(SeatResponse::from)
            .toList();
    }
}
