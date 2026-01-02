package org.datarize.show_reservation.domain.repository;

import java.util.Optional;

import org.datarize.show_reservation.domain.User;

public interface UserRepository {

    User save(User user);

    boolean existsByUserId(final String userId);

    Optional<User> findByUserId(final String userId);
}
