package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.dto.TheatreRequestDTO;
import com.tixora.dto.TheatreResponseDTO;
import com.tixora.service.TheatreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TheatreController.class)
class TheatreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TheatreService theatreService;

    @Autowired
    private ObjectMapper objectMapper;

    private TheatreResponseDTO theatreResponseDTO;

    @BeforeEach
    void setUp() {
        theatreResponseDTO = new TheatreResponseDTO(1L, "PVR", "Bangalore");
    }

    @Test
    @WithMockUser
    void getAllTheatres() throws Exception {
        when(theatreService.findAll()).thenReturn(Collections.singletonList(theatreResponseDTO));

        mockMvc.perform(get("/theatres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("PVR"));
    }

    @Test
    @WithMockUser
    void getTheatreById() throws Exception {
        when(theatreService.findById(1L)).thenReturn(theatreResponseDTO);

        mockMvc.perform(get("/theatres/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PVR"));
    }

    @Test
    @WithMockUser
    void createTheatre() throws Exception {
        TheatreRequestDTO theatreRequestDTO = new TheatreRequestDTO("PVR", "Bangalore");
        when(theatreService.save(any(TheatreRequestDTO.class))).thenReturn(theatreResponseDTO);

        mockMvc.perform(post("/theatres")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(theatreRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("PVR"));
    }

    @Test
    @WithMockUser
    void updateTheatre() throws Exception {
        TheatreRequestDTO theatreRequestDTO = new TheatreRequestDTO("PVR Updated", "Bangalore");
        TheatreResponseDTO updatedResponse = new TheatreResponseDTO(1L, "PVR Updated", "Bangalore");
        when(theatreService.update(eq(1L), any(TheatreRequestDTO.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/theatres/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(theatreRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PVR Updated"));
    }

    @Test
    @WithMockUser
    void deleteTheatre() throws Exception {
        mockMvc.perform(delete("/theatres/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
