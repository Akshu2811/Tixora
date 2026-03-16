package com.tixora.repository;

import com.tixora.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Set;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Query("SELECT s.seatNumber FROM Seat s WHERE s.screen.id = :screenId")
    Set<String> findSeatNumbersByScreenId(@Param("screenId") Long screenId);

    List<Seat> findByScreenId(Long screenId);
}
