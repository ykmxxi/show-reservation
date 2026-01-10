package org.datarize.show_reservation.domain.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.datarize.show_reservation.domain.Seat;
import org.datarize.show_reservation.domain.SeatStatus;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.User;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository {

    Seat save(Seat seat);

    List<Seat> findAllByShow(final Show show);

    List<Seat> findAllById(final Iterable<Long> ids);

    /**
     * 비관적 락(NOWAIT)으로 좌석 조회
     * - 락 획득 순서를 ID 오름차순으로 보장하여 데드락 방지
     * - jakarta.persistence.lock.timeout = 0: 락을 즉시 획득할 수 없으면 대기하지 않고 예외 발생 (NOWAIT)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "0")})
    @Query("SELECT s FROM Seat s WHERE s.id IN :ids ORDER BY s.id")
    List<Seat> findAllByIdForUpdateNoWait(@Param("ids") Iterable<Long> ids);

    /**
     * 비관적 락(SKIP LOCKED)으로 가용 좌석 조회 (네이티브 쿼리)
     * - 자동 배정 기능 등에서 사용 가능
     * - 락이 걸린 행은 건너뛰고 즉시 조회
     */
    @Query(value = "SELECT * FROM seat s WHERE s.show_id = :showId AND s.status = 'AVAILABLE' LIMIT :limit FOR UPDATE SKIP LOCKED", nativeQuery = true)
    List<Seat> findAvailableSeatsForUpdateSkipLocked(@Param("showId") Long showId, @Param("limit") int limit);
    
    List<Seat> findAllByShowAndHeldBy(final Show show, final User user);

    List<Seat> findAllByShowAndStatusAndHeldBy(final Show show, final SeatStatus status, final User user);
}
