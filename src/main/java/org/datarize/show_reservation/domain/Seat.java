package org.datarize.show_reservation.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "seat")
@Entity
public class Seat {

    private static final int HOLD_EXPIRATION_MINUTES = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version = 0L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @Embedded
    @Column
    private Position position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatGrade grade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "held_by_user_id")
    private User heldBy;

    @Column
    private LocalDateTime heldAt;

    public Seat(final Show show, final Position position, final SeatGrade grade,
        final SeatType type, final SeatStatus status) {
        this.show = show;
        this.position = position;
        this.grade = grade;
        this.type = type;
        this.status = status;
    }

    public int getPrice() {
        return show.getPriceByGrade(grade);
    }

    public boolean isAvailable() {
        if (status == SeatStatus.AVAILABLE) {
            return true;
        }
        if (status == SeatStatus.HELD && isHoldExpired()) {
            return true;
        }
        return false;
    }

    public boolean isHeldBy(final User user) {
        return status == SeatStatus.HELD
            && heldBy != null
            && heldBy.getId().equals(user.getId())
            && !isHoldExpired();
    }

    public boolean isHoldExpired() {
        if (heldAt == null) {
            return true;
        }
        return LocalDateTime.now().isAfter(heldAt.plusMinutes(HOLD_EXPIRATION_MINUTES));
    }

    public boolean isCoupleSeat() {
        return type == SeatType.COUPLE;
    }

    public void hold(final User user) {
        if (!isAvailable()) {
            throw new IllegalStateException("예약 가능한 좌석이 아닙니다.");
        }
        this.status = SeatStatus.HELD;
        this.heldBy = user;
        this.heldAt = LocalDateTime.now();
    }

    public void releaseHold() {
        this.status = SeatStatus.AVAILABLE;
        this.heldBy = null;
        this.heldAt = null;
    }

    public void reserve(final User user) {
        if (!isHeldBy(user)) {
            throw new IllegalStateException("본인이 임시 배정한 좌석만 예약할 수 있습니다.");
        }
        this.status = SeatStatus.RESERVED;
        this.heldBy = null;
        this.heldAt = null;
    }

    public void cancelReservation() {
        if (status != SeatStatus.RESERVED) {
            throw new IllegalStateException("예약된 좌석이 아닙니다.");
        }
        this.status = SeatStatus.AVAILABLE;
    }
}
