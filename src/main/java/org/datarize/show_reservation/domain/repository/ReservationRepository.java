package org.datarize.show_reservation.domain.repository;

import org.datarize.show_reservation.domain.Reservation;

public interface ReservationRepository {

    Reservation save(final Reservation reservation);
}
