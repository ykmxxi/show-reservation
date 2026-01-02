package org.datarize.show_reservation.application;

import org.datarize.show_reservation.application.request.RegisterUserRequest;
import org.datarize.show_reservation.application.response.UserResponse;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse registerUser(final RegisterUserRequest request) {
        if (userRepository.existsByUserId(request.userId())) {
            throw new IllegalArgumentException("이미 존재하는 사용자 ID 입니다.");
        }

        User user = userRepository.save(new User(request.userId(), request.name(), request.birthDate()));
        return UserResponse.from(user);
    }
}
