package org.datarize.show_reservation.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
@Table(name = "shows")
@Entity
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int round;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private boolean earlyBirdDiscount;

    @Column(nullable = false)
    private int vipPrice;

    @Column(nullable = false)
    private int rPrice;

    @Column(nullable = false)
    private int sPrice;

    @Column(nullable = false)
    private int aPrice;

    public Show(final String title, final int round, final LocalDate date, final LocalTime time,
        final boolean earlyBirdDiscount, final int vipPrice, final int rPrice,
        final int sPrice, final int aPrice) {
        this.title = title;
        this.round = round;
        this.date = date;
        this.time = time;
        this.earlyBirdDiscount = earlyBirdDiscount;
        this.vipPrice = vipPrice;
        this.rPrice = rPrice;
        this.sPrice = sPrice;
        this.aPrice = aPrice;
    }

    public int getPriceByGrade(final SeatGrade grade) {
        return switch (grade) {
            case VIP -> vipPrice;
            case R -> rPrice;
            case S -> sPrice;
            case A -> aPrice;
        };
    }

    public boolean hasStarted() {
        LocalDateTime showDateTime = LocalDateTime.of(date, time);
        return LocalDateTime.now().isAfter(showDateTime);
    }
}
