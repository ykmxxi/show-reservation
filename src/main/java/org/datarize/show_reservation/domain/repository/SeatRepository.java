package org.datarize.show_reservation.domain.repository;

import java.util.List;

import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;

public interface SeatRepository {

    Seat save(Seat seat);

    List<Seat> findAllByShow(final Show show);

    List<Seat> findAllById(final Iterable<Long> ids);

    /**
     * 비관적 락으로 좌석 조회
     * - ORDER BY s.id: 락 획득 순서를 ID 오름차순으로 보장하여 데드락 방지
     * - lock.timeout = 3000ms: 3초 대기 후 실패 처리 (무한 대기 방지)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000")})
    @Query("SELECT s FROM Seat s WHERE s.id IN :ids ORDER BY s.id")
    List<Seat> findAllByIdWithLock(@Param("ids") Iterable<Long> ids);

    List<Seat> findAllByShowAndHeldBy(final Show show, final User user);

    List<Seat> findAllByShowAndStatusAndHeldBy(final Show show, final SeatStatus status, final User user);
}
