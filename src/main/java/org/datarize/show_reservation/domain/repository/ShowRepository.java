package org.datarize.show_reservation.domain.repository;

import java.util.Optional;

import org.datarize.show_reservation.domain.Show;

public interface ShowRepository {

    Optional<Show> findById(final Long id);

    boolean existsById(final Long id);
}
