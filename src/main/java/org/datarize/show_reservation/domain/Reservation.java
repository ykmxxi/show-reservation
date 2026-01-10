package org.datarize.show_reservation.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "reservation")
@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToMany
    @JoinTable(
        name = "reservation_seat",
        joinColumns = @JoinColumn(name = "reservation_id"),
        inverseJoinColumns = @JoinColumn(name = "seat_id", unique = true)
    )
    private List<Seat> seats = new ArrayList<>();

    @Column(nullable = false)
    private int originalPrice;

    @Column(nullable = false)
    private int earlyBirdDiscountAmount;

    @Column(nullable = false)
    private int youthDiscountAmount;

    @Column(nullable = false)
    private int cardDiscountAmount;

    @Column(nullable = false)
    private int finalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardCompany cardCompany;

    @Column(nullable = false)
    private LocalDateTime reservedAt;

    public Reservation(final User user, final Show show, final List<Seat> seats,
        final int originalPrice, final int earlyBirdDiscountAmount,
        final int youthDiscountAmount, final int cardDiscountAmount,
        final int finalPrice, final CardCompany cardCompany) {
        this.user = user;
        this.show = show;
        this.seats = new ArrayList<>(seats);
        this.originalPrice = originalPrice;
        this.earlyBirdDiscountAmount = earlyBirdDiscountAmount;
        this.youthDiscountAmount = youthDiscountAmount;
        this.cardDiscountAmount = cardDiscountAmount;
        this.finalPrice = finalPrice;
        this.cardCompany = cardCompany;
        this.reservedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (show.hasStarted()) {
            throw new IllegalStateException("공연이 시작된 후에는 예약을 취소할 수 없습니다.");
        }

        for (Seat seat : seats) {
            seat.cancelReservation();
        }
    }
}
