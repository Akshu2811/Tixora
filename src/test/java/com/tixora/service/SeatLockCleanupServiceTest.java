package com.tixora.service;

import com.tixora.model.Show;
import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.repository.ShowSeatRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SeatLockCleanupServiceTest {

    @Mock
    private ShowSeatRepository showSeatRepository;

    @InjectMocks
    private SeatLockCleanupService seatLockCleanupService;

    @Captor
    private ArgumentCaptor<ShowSeat> seatArgumentCaptor;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testReleaseExpiredSeatLocks() {
        Show show = new Show();
        ShowSeat expiredSeat = new ShowSeat();
        expiredSeat.setId(1L);
        expiredSeat.setShow(show);
        expiredSeat.setStatus(ShowSeatStatus.LOCKED);
        expiredSeat.setLockedAt(LocalDateTime.now().minusMinutes(10));

        when(showSeatRepository.findByStatusAndLockedAtBefore(any(), any())).thenReturn(List.of(expiredSeat));

        seatLockCleanupService.releaseExpiredSeatLocks();

        verify(showSeatRepository, times(1)).save(seatArgumentCaptor.capture());
        ShowSeat savedSeat = seatArgumentCaptor.getValue();
        assertEquals(ShowSeatStatus.AVAILABLE, savedSeat.getStatus());
        assertEquals(null, savedSeat.getLockedAt());
    }

    @Test
    public void testReleaseExpiredSeatLocks_NoExpiredSeats() {
        when(showSeatRepository.findByStatusAndLockedAtBefore(any(), any())).thenReturn(Collections.emptyList());

        seatLockCleanupService.releaseExpiredSeatLocks();

        verify(showSeatRepository, never()).save(any());
    }
}
