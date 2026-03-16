package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.dto.ScreenRequestDTO;
import com.tixora.dto.ScreenResponseDTO;
import com.tixora.service.ScreenService;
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

@WebMvcTest(ScreenController.class)
class ScreenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ScreenService screenService;

    @Autowired
    private ObjectMapper objectMapper;

    private ScreenResponseDTO screenResponseDTO;

    @BeforeEach
    void setUp() {
        screenResponseDTO = new ScreenResponseDTO(1L, "Screen 1", 1L);
    }

    @Test
    @WithMockUser
    void createScreen() throws Exception {
        ScreenRequestDTO requestDTO = new ScreenRequestDTO("Screen 1", 1L);

        when(screenService.createScreen(any(ScreenRequestDTO.class))).thenReturn(screenResponseDTO);

        mockMvc.perform(post("/screens")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Screen 1"));
    }

    @Test
    @WithMockUser
    void getAllScreens() throws Exception {
        when(screenService.findAllScreens()).thenReturn(Collections.singletonList(screenResponseDTO));

        mockMvc.perform(get("/screens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Screen 1"));
    }

    @Test
    @WithMockUser
    void getScreenById() throws Exception {
        when(screenService.findScreenById(1L)).thenReturn(screenResponseDTO);

        mockMvc.perform(get("/screens/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Screen 1"));
    }

    @Test
    @WithMockUser
    void updateScreen() throws Exception {
        ScreenRequestDTO requestDTO = new ScreenRequestDTO("Updated Screen", 1L);
        ScreenResponseDTO updatedResponseDTO = new ScreenResponseDTO(1L, "Updated Screen", 1L);

        when(screenService.updateScreen(eq(1L), any(ScreenRequestDTO.class))).thenReturn(updatedResponseDTO);

        mockMvc.perform(put("/screens/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Screen"));
    }

    @Test
    @WithMockUser
    void deleteScreen() throws Exception {
        mockMvc.perform(delete("/screens/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
