package org.datarize.show_reservation.infrastructure.jpa;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatJpaRepository extends SeatRepository, JpaRepository<Seat, Long> {

    List<Seat> findAllByShow(final Show show);
}
