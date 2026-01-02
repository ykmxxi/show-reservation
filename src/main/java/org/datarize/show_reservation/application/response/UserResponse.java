package org.datarize.show_reservation.application.response;

import org.datarize.show_reservation.domain.User;

public record UserResponse(
    Long id
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId());
    }
}
