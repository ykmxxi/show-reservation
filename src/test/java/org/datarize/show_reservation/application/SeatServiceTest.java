// package org.datarize.show_reservation.application;
//
// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.lenient;
// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
//
// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.List;
// import java.util.Optional;
// import org.datarize.show_reservation.application.request.HoldSeatRequest;
// import org.datarize.show_reservation.application.response.HoldSeatResponse;
// import org.datarize.show_reservation.application.response.SeatResponse;
// import org.datarize.show_reservation.common.exception.ErrorCode;
// import org.datarize.show_reservation.common.exception.SeatAlreadyTakenException;
// import org.datarize.show_reservation.domain.Position;
// import org.datarize.show_reservation.domain.Seat;
// import org.datarize.show_reservation.domain.SeatGrade;
// import org.datarize.show_reservation.domain.SeatStatus;
// import org.datarize.show_reservation.domain.SeatType;
// import org.datarize.show_reservation.domain.Show;
// import org.datarize.show_reservation.domain.User;
// import org.datarize.show_reservation.domain.repository.SeatRepository;
// import org.datarize.show_reservation.domain.repository.ShowRepository;
// import org.datarize.show_reservation.domain.repository.UserRepository;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
//
// @ExtendWith(MockitoExtension.class)
// class SeatServiceTest {
//
//     @InjectMocks
//     private SeatService seatService;
//     @Mock
//     private ShowRepository showRepository;
//     @Mock
//     private SeatRepository seatRepository;
//     @Mock
//     private UserRepository userRepository;
//     @Mock
//     private Show show;
//     @Mock
//     private User user;
//
//     @BeforeEach
//     void setUp() {
//         lenient().when(show.getId()).thenReturn(1L);
//         lenient().when(user.getUserId()).thenReturn("user123");
//         lenient().when(user.getId()).thenReturn(1L); // User also needs an ID for isHeldBy
//         lenient().when(show.getPriceByGrade(any())).thenReturn(150000); // Default mock for price
//     }
//
//     @DisplayName("공연의 좌석 목록을 조회한다.")
//     @Test
//     void findSeatsByShowId() {
//         // given
//         Seat seat1 = mock(Seat.class);
//         Seat seat2 = mock(Seat.class);
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllByShow(show)).thenReturn(List.of(seat1, seat2));
//
//         // when
//         List<SeatResponse> result = seatService.findSeatsByShowId(show.getId());
//
//         // then
//         assertThat(result).hasSize(2);
//     }
//
//     @DisplayName("존재하지 않는 공연의 좌석 조회 시 실패한다.")
//     @Test
//     void findSeatsByShowId_fail_when_show_not_exists() {
//         // given
//         when(showRepository.findById(any())).thenReturn(Optional.empty());
//
//         // when & then
//         assertThatThrownBy(() -> seatService.findSeatsByShowId(9999L))
//             .isInstanceOf(IllegalArgumentException.class)
//             .hasMessage("존재하지 않는 공연입니다.");
//     }
//
//     @DisplayName("좌석을 임시 배정한다.")
//     @Test
//     void holdSeats() {
//         // given
//         Seat seat1 = mock(Seat.class);
//         Seat seat2 = mock(Seat.class);
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(1L, 2L));
//
//         // Mocks for the main logic path
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllById(request.seatIds())).thenReturn(List.of(seat1, seat2));
//         when(seat1.isAvailable()).thenReturn(true);
//         when(seat2.isAvailable()).thenReturn(true);
//
//         // Mocks for validation (validateSeatsForShow)
//         lenient().when(seat1.getShow()).thenReturn(show);
//         lenient().when(seat2.getShow()).thenReturn(show);
//
//         // Mocks for response creation
//         when(seat1.getId()).thenReturn(1L);
//         when(seat1.getPosition()).thenReturn(new Position(1, 1));
//         when(seat1.getGrade()).thenReturn(SeatGrade.VIP);
//         when(seat1.getType()).thenReturn(SeatType.REGULAR);
//         when(seat1.getPrice()).thenCallRealMethod(); // Calls real getPrice() which uses mocked show
//
//         when(seat2.getId()).thenReturn(2L);
//         when(seat2.getPosition()).thenReturn(new Position(1, 2));
//         when(seat2.getGrade()).thenReturn(SeatGrade.VIP);
//         when(seat2.getType()).thenReturn(SeatType.REGULAR);
//         when(seat2.getPrice()).thenCallRealMethod();
//
//
//         // when
//         HoldSeatResponse result = seatService.holdSeats(show.getId(), request);
//
//         // then
//         assertThat(result.heldSeats()).hasSize(2);
//         verify(seat1).hold(user);
//         verify(seat2).hold(user);
//     }
//
//     @DisplayName("존재하지 않는 사용자는 좌석을 임시 배정할 수 없다.")
//     @Test
//     void holdSeats_fail_when_user_not_exists() {
//         // given
//         HoldSeatRequest request = new HoldSeatRequest("nonexistent", List.of(1L));
//         when(userRepository.findByUserId("nonexistent")).thenReturn(Optional.empty());
//
//         // when & then
//         assertThatThrownBy(() -> seatService.holdSeats(1L, request))
//             .isInstanceOf(IllegalArgumentException.class)
//             .hasMessage("존재하지 않는 사용자입니다.");
//     }
//
//     @DisplayName("존재하지 않는 공연에 좌석을 임시 배정할 수 없다.")
//     @Test
//     void holdSeats_fail_when_show_not_exists() {
//         // given
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(1L));
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(any())).thenReturn(Optional.empty());
//
//         // when & then
//         assertThatThrownBy(() -> seatService.holdSeats(9999L, request))
//             .isInstanceOf(IllegalArgumentException.class)
//             .hasMessage("존재하지 않는 공연입니다.");
//     }
//
//     @DisplayName("이미 임시 배정된 좌석은 다른 사용자가 선택할 수 없다.")
//     @Test
//     void holdSeats_fail_when_seat_already_held() {
//         // given
//         Seat heldSeat = mock(Seat.class);
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(1L));
//
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllById(request.seatIds())).thenReturn(List.of(heldSeat));
//         when(heldSeat.isAvailable()).thenReturn(false);
//
//         // when & then
//         assertThatThrownBy(() -> seatService.holdSeats(show.getId(), request))
//             .isInstanceOf(SeatAlreadyTakenException.class)
//             .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SEAT_ALREADY_TAKEN);
//     }
//
//     @DisplayName("커플석은 2석을 함께 선택해야 한다.")
//     @Test
//     void holdSeats_fail_when_couple_seat_not_pair() {
//         // given
//         Seat coupleSeat = mock(Seat.class);
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(1L));
//
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllById(request.seatIds())).thenReturn(List.of(coupleSeat));
//         when(coupleSeat.isAvailable()).thenReturn(true);
//         lenient().when(coupleSeat.getShow()).thenReturn(show);
//         when(coupleSeat.isCoupleSeat()).thenReturn(true);
//
//         // when & then
//         assertThatThrownBy(() -> seatService.holdSeats(show.getId(), request))
//             .isInstanceOf(IllegalArgumentException.class)
//             .hasMessage("커플석은 2석을 함께 선택해야 합니다.");
//     }
//
//     @DisplayName("커플석은 19열과 20열을 함께 선택하면 성공한다.")
//     @Test
//     void holdSeats_success_when_couple_seat_pair() {
//         // given
//         Seat coupleSeat1 = mock(Seat.class);
//         Seat coupleSeat2 = mock(Seat.class);
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(1L, 2L));
//
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllById(request.seatIds())).thenReturn(List.of(coupleSeat1, coupleSeat2));
//         when(coupleSeat1.isAvailable()).thenReturn(true);
//         when(coupleSeat2.isAvailable()).thenReturn(true);
//
//         lenient().when(coupleSeat1.getShow()).thenReturn(show);
//         lenient().when(coupleSeat2.getShow()).thenReturn(show);
//         when(coupleSeat1.isCoupleSeat()).thenReturn(true);
//         when(coupleSeat2.isCoupleSeat()).thenReturn(true);
//         when(coupleSeat1.getPosition()).thenReturn(new Position(1, 19));
//         when(coupleSeat2.getPosition()).thenReturn(new Position(1, 20));
//
//         when(coupleSeat1.getId()).thenReturn(1L);
//         when(coupleSeat1.getGrade()).thenReturn(SeatGrade.VIP);
//         when(coupleSeat1.getType()).thenReturn(SeatType.COUPLE);
//         when(coupleSeat1.getPrice()).thenCallRealMethod();
//         when(coupleSeat2.getId()).thenReturn(2L);
//         when(coupleSeat2.getGrade()).thenReturn(SeatGrade.VIP);
//         when(coupleSeat2.getType()).thenReturn(SeatType.COUPLE);
//         when(coupleSeat2.getPrice()).thenCallRealMethod();
//
//         // when
//         HoldSeatResponse result = seatService.holdSeats(show.getId(), request);
//
//         // then
//         assertThat(result.heldSeats()).hasSize(2);
//         verify(coupleSeat1).hold(user);
//         verify(coupleSeat2).hold(user);
//     }
//
//     @DisplayName("기존에 임시 배정된 좌석이 있으면 해제하고 새로 임시 배정한다.")
//     @Test
//     void holdSeats_releases_existing_holds() {
//         // given
//         Seat existingSeat = mock(Seat.class);
//         Seat newSeat = mock(Seat.class);
//         HoldSeatRequest request = new HoldSeatRequest(user.getUserId(), List.of(2L));
//
//         when(userRepository.findByUserId(user.getUserId())).thenReturn(Optional.of(user));
//         when(showRepository.findById(show.getId())).thenReturn(Optional.of(show));
//         when(seatRepository.findAllById(request.seatIds())).thenReturn(List.of(newSeat));
//         when(seatRepository.findAllByShowAndStatusAndHeldBy(show, SeatStatus.HELD, user)).thenReturn(List.of(existingSeat));
//         when(newSeat.isAvailable()).thenReturn(true); // new seat is available
//         lenient().when(existingSeat.isHoldExpired()).thenReturn(false); // existing hold is not expired
//
//         // Mocks for validation (validateSeatsForShow)
//         lenient().when(existingSeat.getShow()).thenReturn(show);
//         lenient().when(newSeat.getShow()).thenReturn(show);
//
//         // Mocks for response creation
//         when(newSeat.getId()).thenReturn(2L);
//         when(newSeat.getPosition()).thenReturn(new Position(1, 2));
//         when(newSeat.getGrade()).thenReturn(SeatGrade.VIP);
//         when(newSeat.getType()).thenReturn(SeatType.REGULAR);
//         when(newSeat.getPrice()).thenCallRealMethod();
//
//
//         // when
//         seatService.holdSeats(show.getId(), request);
//
//         // then
//         verify(existingSeat).releaseHold();
//         verify(newSeat).hold(user);
//     }
// }
