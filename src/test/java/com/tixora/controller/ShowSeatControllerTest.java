package com.tixora.controller;

import com.tixora.dto.SeatDTO;
import com.tixora.model.SeatType;
import com.tixora.model.ShowSeatStatus;
import com.tixora.service.ShowSeatService;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShowSeatController.class)
public class ShowSeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShowSeatService showSeatService;

    @Test
    @WithMockUser
    public void testGetSeatsByShowId() throws Exception {
        SeatDTO seatDTO = new SeatDTO();
        seatDTO.setId(1L);
        seatDTO.setSeatNumber("A1");
        seatDTO.setSeatType(SeatType.REGULAR);
        seatDTO.setPrice(new BigDecimal("10.00"));
        seatDTO.setStatus(ShowSeatStatus.AVAILABLE);

        when(showSeatService.getSeatsByShowId(1L)).thenReturn(Collections.singletonList(seatDTO));

        mockMvc.perform(get("/shows/1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].seatNumber").value("A1"))
                .andExpect(jsonPath("$[0].seatType").value("REGULAR"))
                .andExpect(jsonPath("$[0].price").value(10.00))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }
}
