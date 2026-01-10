package org.datarize.show_reservation.application;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.datarize.show_reservation.application.request.HoldSeatRequest;
import org.datarize.show_reservation.application.response.HoldSeatResponse;
import org.datarize.show_reservation.application.response.SeatResponse;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.SeatRepository;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class SeatService {

    private static final int HOLD_EXPIRATION_MINUTES = 5;
    private static final int COUPLE_SEAT_FIRST_COLUMN = 19;
    private static final int COUPLE_SEAT_SECOND_COLUMN = 20;

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<SeatResponse> findSeatsByShowId(final Long showId) {
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        return seatRepository.findAllByShow(show).stream()
            .map(SeatResponse::from)
            .toList();
    }

    /**
     * 좌석 임시 배정 (리팩토링: Double-Checked Locking + NOWAIT 적용)
     */
    @Transactional
    public HoldSeatResponse holdSeats(final Long showId, final HoldSeatRequest request) {
        User user = userRepository.findByUserId(request.userId())
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공연입니다."));

        List<Long> sortedSeatIds = request.seatIds().stream().sorted().toList();

        // --- Double-Checked Locking ---
        // 1단계 (Check 1 - No Lock): 락 없이 상태를 먼저 확인하여 불필요한 락 시도 회피
        List<Seat> existingSeats = seatRepository.findAllById(sortedSeatIds);
        if (existingSeats.size() != sortedSeatIds.size()) {
            throw new IllegalArgumentException("존재하지 않는 좌석이 포함되어 있습니다.");
        }
        for (Seat seat : existingSeats) {
            if (!seat.isAvailable()) {
                throw new IllegalStateException("이미 선택된 좌석이 포함되어 있습니다. (사전 확인)");
            }
        }

        // 영속성 컨텍스트 분리 (JPA 1차 캐시를 무시하고 DB에서 최신 데이터를 가져오기 위함)
        existingSeats.forEach(entityManager::detach);

        // 2단계 (Check 2 - With Lock): NOWAIT 옵션으로 비관적 락 획득 시도 (즉시 실패)
        // findAllByIdForUpdateNoWait 호출 시 PESSIMISTIC_WRITE 락이 즉시 실패하면
        // PessimisticLockingFailureException이 발생하며, 트랜잭션 롤백과 함께 메서드가 종료됨.
        // 이는 ControllerAdvice에서 409 Conflict 등으로 처리될 수 있음.
        List<Seat> seatsToHold = seatRepository.findAllByIdForUpdateNoWait(sortedSeatIds);

        // 락 획득 성공 후, 최종 상태 검증 및 비즈니스 로직 처리
        validateSeatsForShow(seatsToHold, show);
        validateCoupleSeats(seatsToHold);
        
        // 락을 획득한 후의 최종 상태 확인. (non-locking read와 locking read 사이의 경쟁 조건 방어)
        for (Seat seat : seatsToHold) {
            if (!seat.isAvailable()) {
                throw new IllegalStateException("좌석 선점 경쟁에서 밀렸습니다. 다른 좌석을 선택해주세요.");
            }
        }

        // 트랜잭션 범위 최소화: 다른 사용자의 기존 임시배정 좌석 해제는 별도 트랜잭션으로 분리 가능
        // (요구사항에 따라 이 로직을 별도 서비스 메서드로 분리하는 것을 고려)
        releaseExistingHolds(show, user);

        for (Seat seat : seatsToHold) {
            seat.hold(user);
        }

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(HOLD_EXPIRATION_MINUTES);

        List<HoldSeatResponse.HeldSeatInfo> heldSeatInfos = seatsToHold.stream()
            .map(seat -> new HoldSeatResponse.HeldSeatInfo(
                seat.getId(),
                seat.getPosition().getRow(),
                seat.getPosition().getColumn(),
                seat.getGrade().name(),
                seat.getType().name(),
                seat.getPrice()
            ))
            .toList();

        return new HoldSeatResponse(heldSeatInfos, expiresAt);
    }
    
    private void validateSeatsForShow(final List<Seat> seats, final Show show) {
        boolean allBelongToShow = seats.stream()
            .allMatch(seat -> seat.getShow().getId().equals(show.getId()));

        if (!allBelongToShow) {
            throw new IllegalArgumentException("해당 공연의 좌석이 아닙니다.");
        }
    }

    private void validateCoupleSeats(final List<Seat> seats) {
        Map<Integer, List<Seat>> coupleSeatsGroupedByRow = seats.stream()
            .filter(Seat::isCoupleSeat)
            .collect(Collectors.groupingBy(seat -> seat.getPosition().getRow()));

        for (Map.Entry<Integer, List<Seat>> entry : coupleSeatsGroupedByRow.entrySet()) {
            List<Seat> coupleSeatsInRow = entry.getValue();

            if (coupleSeatsInRow.size() != 2) {
                throw new IllegalArgumentException("커플석은 2석을 함께 선택해야 합니다.");
            }

            boolean hasColumn19 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_FIRST_COLUMN);
            boolean hasColumn20 = coupleSeatsInRow.stream()
                .anyMatch(seat -> seat.getPosition().getColumn() == COUPLE_SEAT_SECOND_COLUMN);

            if (!hasColumn19 || !hasColumn20) {
                throw new IllegalArgumentException("커플석은 19열과 20열을 함께 선택해야 합니다.");
            }
        }
    }

    // 이 메서드는 이제 사용되지 않으므로 제거하거나, holdSeats 내부의 로직으로 통합되었습니다.
    // private void validateSeatsAvailable(final List<Seat> seats, final User user) { ... }

    private void releaseExistingHolds(final Show show, final User user) {
        List<Seat> existingHeldSeats = seatRepository.findAllByShowAndStatusAndHeldBy(
            show, SeatStatus.HELD, user);

        for (Seat seat : existingHeldSeats) {
            if (!seat.isHoldExpired()) {
                seat.releaseHold();
            }
        }
    }
}
