package org.datarize.show_reservation.domain.repository;

import java.util.List;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.Show;

public interface SeatRepository {

    List<Seat> findAllByShow(final Show show);
}
