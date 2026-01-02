package org.datarize.show_reservation.domain.repository;

import java.util.List;
import java.util.Optional;

import org.datarize.show_reservation.domain.Reservation;
import org.datarize.show_reservation.domain.User;

public interface ReservationRepository {

    Reservation save(final Reservation reservation);

    List<Reservation> findAllByUser(final User user);

    Optional<Reservation> findById(final Long id);

    void delete(final Reservation reservation);
}
