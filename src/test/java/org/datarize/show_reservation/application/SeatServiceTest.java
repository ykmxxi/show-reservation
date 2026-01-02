package org.datarize.show_reservation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.domain.Position;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatGrade;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.SeatType;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@Import(SeatService.class)
@DataJpaTest
class SeatServiceTest {

    @Autowired
    private SeatService seatService;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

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

    @DisplayName("공연의 좌석 목록을 조회한다.")
    @Test
    void findSeatsByShowId() {
        // given
        seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
        seatRepository.save(new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));

        // when
        List<SeatResponse> result = seatService.findSeatsByShowId(show.getId());

        // then
        assertThat(result).hasSize(2);
    }

    @DisplayName("존재하지 않는 공연의 좌석 조회 시 실패한다.")
    @Test
    void findSeatsByShowId_fail_when_show_not_exists() {
        // when & then
        assertThatThrownBy(() -> seatService.findSeatsByShowId(9999L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 공연입니다.");
    }

    @DisplayName("좌석을 임시 배정한다.")
    @Test
    void holdSeats() {
        // given
        Seat seat1 = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));
        Seat seat2 = seatRepository.save(new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat1.getId(), seat2.getId()));

        // when
        HoldSeatResponse result = seatService.holdSeats(show.getId(), request);

        // then
        assertThat(result.heldSeats()).hasSize(2);
        assertThat(result.expiresAt()).isNotNull();
    }

    @DisplayName("존재하지 않는 사용자는 좌석을 임시 배정할 수 없다.")
    @Test
    void holdSeats_fail_when_user_not_exists() {
        // given
        Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest("nonexistent", List.of(seat.getId()));

        // when & then
        assertThatThrownBy(() -> seatService.holdSeats(show.getId(), request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 사용자입니다.");
    }

    @DisplayName("존재하지 않는 공연에 좌석을 임시 배정할 수 없다.")
    @Test
    void holdSeats_fail_when_show_not_exists() {
        // given
        Seat seat = seatRepository.save(new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));

        // when & then
        assertThatThrownBy(() -> seatService.holdSeats(9999L, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("존재하지 않는 공연입니다.");
    }

    @DisplayName("이미 임시 배정된 좌석은 다른 사용자가 선택할 수 없다.")
    @Test
    void holdSeats_fail_when_seat_already_held() {
        // given
        User otherUser = userRepository.save(new User("other123", "김철수", LocalDate.of(1990, 1, 15)));

        Seat seat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        seat.hold(otherUser);
        seatRepository.save(seat);

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(seat.getId()));

        // when & then
        assertThatThrownBy(() -> seatService.holdSeats(show.getId(), request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("이미 선택된 좌석이 있습니다.");
    }

    @DisplayName("커플석은 2석을 함께 선택해야 한다.")
    @Test
    void holdSeats_fail_when_couple_seat_not_pair() {
        // given
        Seat coupleSeat = seatRepository.save(new Seat(show, new Position(1, 19), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(coupleSeat.getId()));

        // when & then
        assertThatThrownBy(() -> seatService.holdSeats(show.getId(), request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("커플석은 2석을 함께 선택해야 합니다.");
    }

    @DisplayName("커플석은 19열과 20열을 함께 선택하면 성공한다.")
    @Test
    void holdSeats_success_when_couple_seat_pair() {
        // given
        Seat coupleSeat1 = seatRepository.save(new Seat(show, new Position(1, 19), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));
        Seat coupleSeat2 = seatRepository.save(new Seat(show, new Position(1, 20), SeatGrade.VIP, SeatType.COUPLE, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(coupleSeat1.getId(), coupleSeat2.getId()));

        // when
        HoldSeatResponse result = seatService.holdSeats(show.getId(), request);

        // then
        assertThat(result.heldSeats()).hasSize(2);
    }

    @DisplayName("기존에 임시 배정된 좌석이 있으면 해제하고 새로 임시 배정한다.")
    @Test
    void holdSeats_releases_existing_holds() {
        // given
        Seat existingSeat = new Seat(show, new Position(1, 1), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE);
        existingSeat.hold(user);
        seatRepository.save(existingSeat);

        Seat newSeat = seatRepository.save(new Seat(show, new Position(1, 2), SeatGrade.VIP, SeatType.REGULAR, SeatStatus.AVAILABLE));

        HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(newSeat.getId()));

        // when
        HoldSeatResponse result = seatService.holdSeats(show.getId(), request);

        // then
        assertThat(result.heldSeats()).hasSize(1);

        List<Seat> releasedSeats = seatRepository.findAllById(List.of(existingSeat.getId()));
        assertThat(releasedSeats.get(0).getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }
}
