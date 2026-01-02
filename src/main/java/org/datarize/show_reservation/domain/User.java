package org.datarize.show_reservation.domain;

import java.time.LocalDate;
import java.time.Period;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users")
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate birthDate;

    public User(final String userId, final String name, final LocalDate birthDate) {
        validateUserId(userId);
        validateName(name);
        validateBirthDate(birthDate);
        this.userId = userId;
        this.name = name;
        this.birthDate = birthDate;
    }

    private void validateUserId(final String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("사용자 ID는 1자 이상이어야 합니다.");
        }
    }

    private void validateName(final String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 1자 이상이어야 합니다.");
        }
    }

    private void validateBirthDate(final LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("생년월일은 필수입니다.");
        }
    }

    public boolean isYouth(final LocalDate referenceDate) {
        int age = Period.between(birthDate, referenceDate).getYears();
        return age < 19;
    }
}
