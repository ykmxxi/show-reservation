package org.datarize.show_reservation.domain.repository;

import java.util.List;
import java.util.Optional;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;

public interface SeatRepository {

    Seat save(Seat seat);

    List<Seat> findAllByShow(final Show show);

    List<Seat> findAllById(final Iterable<Long> ids);

    List<Seat> findAllByShowAndHeldBy(final Show show, final User user);

    List<Seat> findAllByShowAndStatusAndHeldBy(final Show show, final SeatStatus status, final User user);
}
