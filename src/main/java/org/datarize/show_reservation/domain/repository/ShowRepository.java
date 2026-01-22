package org.datarize.show_reservation.domain.repository;

import java.util.List;
import java.util.Optional;

import org.datarize.show_reservation.domain.Show;

public interface ShowRepository {

    Show save(Show show);

    Optional<Show> findById(final Long id);

    boolean existsById(final Long id);

    List<Show> findAll();
}
