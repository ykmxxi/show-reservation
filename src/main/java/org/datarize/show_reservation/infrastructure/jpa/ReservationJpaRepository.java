package org.datarize.show_reservation.infrastructure.jpa;

import org.datarize.show_reservation.domain.Reservation;
import org.datarize.show_reservation.domain.repository.ReservationRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationJpaRepository extends ReservationRepository, JpaRepository<Reservation, Long> {
}
