package com.tixora.service;

import com.tixora.dto.SeatDTO;
import com.tixora.exception.ScreenNotFoundException;
import com.tixora.exception.SeatAlreadyExistsException;
import com.tixora.model.Screen;
import com.tixora.model.Seat;
import com.tixora.model.SeatType;
import com.tixora.repository.ScreenRepository;
import com.tixora.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ScreenServiceTest {

    @InjectMocks
    private ScreenService screenService;

    @Mock
    private ScreenRepository screenRepository;

    @Mock
    private SeatRepository seatRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAddSeats_Success() {
        Screen screen = new Screen();
        screen.setId(1L);
        screen.setSeats(new ArrayList<>());

        when(screenRepository.findById(1L)).thenReturn(Optional.of(screen));

        List<SeatDTO> seats = new ArrayList<>();
        seats.add(new SeatDTO(1L, "A1", SeatType.REGULAR, new BigDecimal("10.00"), null));
        seats.add(new SeatDTO(2L, "A2", SeatType.PREMIUM, new BigDecimal("15.00"), null));

        screenService.addSeats(1L, seats);

        verify(seatRepository, times(2)).save(any(Seat.class));
    }

    @Test
    public void testAddSeats_ScreenNotFound() {
        when(screenRepository.findById(1L)).thenReturn(Optional.empty());

        List<SeatDTO> seats = new ArrayList<>();
        seats.add(new SeatDTO(1L, "A1", SeatType.REGULAR, new BigDecimal("10.00"), null));

        assertThrows(ScreenNotFoundException.class, () -> {
            screenService.addSeats(1L, seats);
        });
    }

    @Test
    public void testAddSeats_SeatAlreadyExists() {
        Screen screen = new Screen();
        screen.setId(1L);

        when(screenRepository.findById(1L)).thenReturn(Optional.of(screen));
        when(seatRepository.findSeatNumbersByScreenId(1L)).thenReturn(Collections.singleton("A1"));

        List<SeatDTO> seats = new ArrayList<>();
        seats.add(new SeatDTO(1L, "A1", SeatType.REGULAR, new BigDecimal("10.00"), null));

        assertThrows(SeatAlreadyExistsException.class, () -> {
            screenService.addSeats(1L, seats);
        });
    }
}
