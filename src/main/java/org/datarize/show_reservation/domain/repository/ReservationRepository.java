package org.datarize.show_reservation.domain.repository;

import java.util.List;

import org.datarize.show_reservation.domain.Reservation;
import org.datarize.show_reservation.domain.User;

public interface ReservationRepository {

    Reservation save(final Reservation reservation);

    List<Reservation> findAllByUser(final User user);
}
