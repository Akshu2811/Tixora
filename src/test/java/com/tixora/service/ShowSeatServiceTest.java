package com.tixora.service;

import com.tixora.dto.SeatDTO;
import com.tixora.model.Seat;
import com.tixora.model.SeatType;
import com.tixora.model.Show;
import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.repository.ShowSeatRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class ShowSeatServiceTest {

    @Mock
    private ShowSeatRepository showSeatRepository;

    @InjectMocks
    private ShowSeatService showSeatService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetSeatsByShowId() {
        Show show = new Show();
        show.setId(1L);

        Seat seat = new Seat();
        seat.setId(1L);
        seat.setSeatNumber("A1");
        seat.setSeatType(SeatType.REGULAR);

        ShowSeat showSeat = new ShowSeat();
        showSeat.setId(1L);
        showSeat.setShow(show);
        showSeat.setSeat(seat);
        showSeat.setPrice(10.00);
        showSeat.setStatus(ShowSeatStatus.AVAILABLE);

        when(showSeatRepository.findByShowId(1L)).thenReturn(Collections.singletonList(showSeat));

        List<SeatDTO> seatDTOs = showSeatService.getSeatsByShowId(1L);

        assertEquals(1, seatDTOs.size());
        SeatDTO seatDTO = seatDTOs.get(0);
        assertEquals(1L, seatDTO.getId());
        assertEquals("A1", seatDTO.getSeatNumber());
        assertEquals(SeatType.REGULAR, seatDTO.getSeatType());
        assertTrue(new BigDecimal("10.00").compareTo(seatDTO.getPrice()) == 0);
        assertEquals(ShowSeatStatus.AVAILABLE, seatDTO.getStatus());
    }
}
