package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.config.SecurityConfig;
import com.tixora.dto.BookingResponseDTO;
import com.tixora.dto.BookingSeatDTO;
import com.tixora.model.BookingStatus;
import com.tixora.model.SeatType;
import com.tixora.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
public class BookingControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private BookingService bookingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    public void testGetBookingById() throws Exception {
        BookingResponseDTO bookingResponseDTO = new BookingResponseDTO();
        bookingResponseDTO.setBookingId(1L);
        bookingResponseDTO.setShowTitle("Test Show");
        bookingResponseDTO.setStartTime(LocalDateTime.now());
        bookingResponseDTO.setScreenName("Screen 1");
        bookingResponseDTO.setTotalAmount(100.0);
        bookingResponseDTO.setBookingStatus(BookingStatus.CONFIRMED);
        BookingSeatDTO bookingSeatDTO = new BookingSeatDTO("A1", SeatType.REGULAR);
        bookingResponseDTO.setSeats(Collections.singletonList(bookingSeatDTO));
        when(bookingService.getBookingById(1L)).thenReturn(bookingResponseDTO);
        mockMvc.perform(get("/bookings/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1L))
                .andExpect(jsonPath("$.showTitle").value("Test Show"))
                .andExpect(jsonPath("$.screenName").value("Screen 1"))
                .andExpect(jsonPath("$.totalAmount").value(100.0))
                .andExpect(jsonPath("$.bookingStatus").value("CONFIRMED"))
                .andExpect(jsonPath("$.seats[0].seatNumber").value("A1"))
                .andExpect(jsonPath("$.seats[0].seatType").value("REGULAR"));
    }
}
