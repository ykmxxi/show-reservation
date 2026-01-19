package org.datarize.show_reservation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.datarize.show_reservation.application.request.CreateReservationRequest;
import org.datarize.show_reservation.application.response.ReservationResponse;
import org.datarize.show_reservation.domain.CardCompany;
import org.datarize.show_reservation.domain.Position;
import org.datarize.show_reservation.domain.Reservation;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatGrade;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.SeatType;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.ReservationRepository;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ReservationService.class)
@TestPropertySource(properties = {
    "spring.autoconfigure.exclude=org.redisson.spring.starter.RedissonAutoConfiguration,org.redisson.spring.starter.RedissonAutoConfigurationV2",
    "spring.datasource.url=jdbc:tc:mysql:8.0:///reservationservicetestdb",
    "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Show show;
    private User user;

    @BeforeEach
    void setUp() {
        show = showRepository.save(new Show(
            "레미제라블", 1,
            LocalDate.of(2026, 12, 25), LocalTime.of(10, 0),
            true, 150000, 120000, 90000, 60000
        ));

        user = userRepository.save(new User("user123", "홍길동", LocalDate.of(1990, 1, 15)));
    }

    @DisplayName("예약을 확정한다.")
    @Test
    void createReservation() {
        // given
        Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        seat.hold(user);
        seatRepository.save(seat);

        CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.SHINHAN);

        // when
        ReservationResponse result = reservationService.createReservation(request);

        // then
        assertThat(result.reservationId()).isNotNull();
        assertThat(result.seats()).hasSize(1);
    }

    @DisplayName("존재하지 않는 사용자는 예약할 수 없다.")
    @Test
    void createReservation_fail_when_user_not_exists() {
        // given
        CreateReservationRequest request = new CreateReservationRequest("nonexistent", show.getId(), CardCompany.SHINHAN);

        // when & then
        assertThatThrownBy(() -> reservationService.createReservation(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 사용자입니다.");
    }

    @DisplayName("존재하지 않는 공연은 예약할 수 없다.")
    @Test
    void createReservation_fail_when_show_not_exists() {
        // given
        CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), 9999L, CardCompany.SHINHAN);

        // when & then
        assertThatThrownBy(() -> reservationService.createReservation(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 공연입니다.");
    }

    @DisplayName("임시 배정된 좌석이 없으면 예약할 수 없다.")
    @Test
    void createReservation_fail_when_no_held_seats() {
        // given
        CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.SHINHAN);

        // when & then
        assertThatThrownBy(() -> reservationService.createReservation(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("임시 배정된 좌석이 없습니다.");
    }

    @DisplayName("조조 할인이 적용된다.")
    @Test
    void createReservation_with_early_bird_discount() {
        // given
        Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        seat.hold(user);
        seatRepository.save(seat);

        CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), show.getId(), CardCompany.OTHER);

        // when
        ReservationResponse result = reservationService.createReservation(request);

        // then
        assertThat(result.priceInfo().earlyBirdDiscount()).isEqualTo(15000); // 150000 * 10%
    }

    @DisplayName("청소년 할인이 적용된다.")
    @Test
    void createReservation_with_youth_discount() {
        // given
        User youthUser = userRepository.save(new User("youth123", "김청소년", LocalDate.of(2010, 1, 1)));

        Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        seat.hold(youthUser);
        seatRepository.save(seat);

        CreateReservationRequest request = new CreateReservationRequest(youthUser.getUserId(), show.getId(), CardCompany.OTHER);

        // when
        ReservationResponse result = reservationService.createReservation(request);

        // then
        assertThat(result.priceInfo().youthDiscount()).isEqualTo(30000); // 150000 * 20%
    }

    @DisplayName("카드사 할인이 적용된다.")
    @Test
    void createReservation_with_card_discount() {
        // given
        Show noEarlyBirdShow = showRepository.save(new Show(
            "오페라의유령", 2,
            LocalDate.of(2026, 12, 25), LocalTime.of(17, 0),
            false, 170000, 140000, 110000, 80000
        ));

        Seat seat = new Seat(noEarlyBirdShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        seat.hold(user);
        seatRepository.save(seat);

        CreateReservationRequest request = new CreateReservationRequest(user.getUserId(), noEarlyBirdShow.getId(), CardCompany.KB);

        // when
        ReservationResponse result = reservationService.createReservation(request);

        // then
        assertThat(result.priceInfo().cardDiscount()).isEqualTo(8500); // 170000 * 5%
    }

    @DisplayName("사용자의 예약 목록을 조회한다.")
    @Test
    void findReservationsByUserId() {
        // given
        Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));

        reservationRepository.save(new Reservation(
            user, show, List.of(seat),
            150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
        ));

        // when
        List<ReservationResponse> result = reservationService.findReservationsByUserId(user.getUserId());

        // then
        assertThat(result).hasSize(1);
    }

    @DisplayName("존재하지 않는 사용자의 예약 조회 시 실패한다.")
    @Test
    void findReservationsByUserId_fail_when_user_not_exists() {
        // when & then
        assertThatThrownBy(() -> reservationService.findReservationsByUserId("nonexistent"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 사용자입니다.");
    }

    @DisplayName("예약이 없으면 빈 목록을 반환한다.")
    @Test
    void findReservationsByUserId_empty() {
        // when
        List<ReservationResponse> result = reservationService.findReservationsByUserId(user.getUserId());

        // then
        assertThat(result).isEmpty();
    }

    @DisplayName("예약을 취소한다.")
    @Test
    void cancelReservation() {
        // given
        Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));

        Reservation reservation = reservationRepository.save(new Reservation(
            user, show, List.of(seat),
            150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
        ));

        // when
        reservationService.cancelReservation(reservation.getId());

        // then
        assertThat(reservationRepository.findById(reservation.getId())).isEmpty();

        List<Seat> cancelledSeats = seatRepository.findAllById(List.of(seat.getId()));
        assertThat(cancelledSeats.get(0).getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }

    @DisplayName("존재하지 않는 예약은 취소할 수 없다.")
    @Test
    void cancelReservation_fail_when_not_exists() {
        // when & then
        assertThatThrownBy(() -> reservationService.cancelReservation(9999L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 예약입니다.");
    }

    @DisplayName("공연이 시작된 후에는 예약을 취소할 수 없다.")
    @Test
    void cancelReservation_fail_when_show_started() {
        // given
        Show pastShow = showRepository.save(new Show(
            "과거공연", 1,
            LocalDate.of(2020, 1, 1), LocalTime.of(10, 0),
            true, 150000, 120000, 90000, 60000
        ));

        Seat seat = seatRepository.save(new Seat(pastShow, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.RESERVED));

        Reservation reservation = reservationRepository.save(new Reservation(
            user, pastShow, List.of(seat),
            150000, 15000, 0, 0, 135000, CardCompany.SHINHAN
        ));

        // when & then
        assertThatThrownBy(() -> reservationService.cancelReservation(reservation.getId()))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("공연이 시작된 후에는 예약을 취소할 수 없습니다.");
    }
}
