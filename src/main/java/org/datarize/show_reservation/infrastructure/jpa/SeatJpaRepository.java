package org.datarize.show_reservation.infrastructure.jpa;

import java.util.List;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatJpaRepository extends SeatRepository, JpaRepository<Seat, Long> {

    List<Seat> findAllByShow(final Show show);

    List<Seat> findAllByShowAndHeldBy(final Show show, final User user);

    List<Seat> findAllByShowAndStatusAndHeldBy(final Show show, final SeatStatus status, final User user);
}
