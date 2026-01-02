package org.datarize.show_reservation.infrastructure.jpa;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatJpaRepository extends SeatRepository, JpaRepository<Seat, Long> {
}
