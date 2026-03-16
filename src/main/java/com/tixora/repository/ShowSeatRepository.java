package com.tixora.repository;

import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.tixora.model.Booking;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowId(Long showId);
    List<ShowSeat> findByIdIn(List<Long> ids);
    @Query("SELECT s FROM ShowSeat s WHERE s.status = :status AND s.lockedAt < :lockedBefore")
    List<ShowSeat> findByStatusAndLockedAtBefore(ShowSeatStatus status, LocalDateTime lockedBefore);
    List<ShowSeat> findAllByBooking(Booking booking);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShowSeat s WHERE s.id IN :ids")
    List<ShowSeat> findAllByIdInForUpdate(@Param("ids") List<Long> ids);
}
