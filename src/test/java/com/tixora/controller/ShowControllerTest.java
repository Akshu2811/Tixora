package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.config.SecurityConfig;
import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.service.ShowService;
import java.time.LocalDateTime;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShowController.class)
@Import(SecurityConfig.class)
public class ShowControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShowService showService;

    @Autowired
    private ObjectMapper objectMapper;

    private ShowRequestDTO showRequestDTO;
    private ShowResponseDTO showResponseDTO;

    @BeforeEach
    void setUp() {
        showRequestDTO = new ShowRequestDTO();
        showRequestDTO.setMovieId(1L);
        showRequestDTO.setScreenId(1L);
        showRequestDTO.setPricePerSeat(150.0);
        showRequestDTO.setStartTime(LocalDateTime.now());

        showResponseDTO = new ShowResponseDTO();
        showResponseDTO.setId(1L);
        showResponseDTO.setMovieId(1L);
        showResponseDTO.setMovieTitle("Test Movie");
        showResponseDTO.setScreenId(1L);
        showResponseDTO.setTheatreName("Test Theatre");
        showResponseDTO.setPricePerSeat(150.0);
        showResponseDTO.setStartTime(LocalDateTime.now());
    }

    @Test
    void testAddShow() throws Exception {
        when(showService.addShow(any(ShowRequestDTO.class))).thenReturn(showResponseDTO);

        mockMvc.perform(post("/shows")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(showRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.screenId").value(1L));
    }

    @Test
    void testGetAllShows() throws Exception {
        when(showService.getAllShows()).thenReturn(Collections.singletonList(showResponseDTO));

        mockMvc.perform(get("/shows"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void testGetShowById() throws Exception {
        when(showService.getShowById(1L)).thenReturn(showResponseDTO);

        mockMvc.perform(get("/shows/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void testUpdateShow() throws Exception {
        when(showService.updateShow(eq(1L), any(ShowRequestDTO.class))).thenReturn(showResponseDTO);

        mockMvc.perform(put("/shows/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(showRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void testDeleteShow() throws Exception {
        mockMvc.perform(delete("/shows/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetShowsByMovieId() throws Exception {
        when(showService.findShowsByMovieId(1L)).thenReturn(Collections.singletonList(showResponseDTO));

        mockMvc.perform(get("/shows/movie/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void testGetShowsByMovieId_InvalidId() throws Exception {
        mockMvc.perform(get("/shows/movie/0"))
                .andExpect(status().isBadRequest());
    }
}
