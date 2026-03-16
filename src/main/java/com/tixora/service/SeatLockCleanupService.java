package com.tixora.service;

import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.repository.ShowSeatRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SeatLockCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(SeatLockCleanupService.class);
    private final ShowSeatRepository showSeatRepository;

    public SeatLockCleanupService(ShowSeatRepository showSeatRepository) {
        this.showSeatRepository = showSeatRepository;
    }

    @Scheduled(cron = "0 * * * * *")
    public void releaseExpiredSeatLocks() {
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        List<ShowSeat> expiredSeats = showSeatRepository.findByStatusAndLockedAtBefore(ShowSeatStatus.LOCKED, fiveMinutesAgo);

        if (expiredSeats.isEmpty()) {
            return;
        }

        for (ShowSeat seat : expiredSeats) {
            seat.setStatus(ShowSeatStatus.AVAILABLE);
            seat.setLockedAt(null);
            showSeatRepository.save(seat);
            logger.info("Released lock for seat {} in show {}", seat.getId(), seat.getShow().getId());
        }
    }
}
