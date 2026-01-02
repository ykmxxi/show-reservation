package org.datarize.show_reservation.infrastructure.jpa;

import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowJpaRepository extends ShowRepository, JpaRepository<Show, Long> {
}
