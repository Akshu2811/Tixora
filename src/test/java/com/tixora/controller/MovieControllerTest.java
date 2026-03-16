package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.dto.MovieRequestDTO;
import com.tixora.dto.MovieResponseDTO;
import com.tixora.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import com.tixora.config.SecurityConfig;
import org.springframework.context.annotation.Import;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@Import(SecurityConfig.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addMovie() throws Exception {
        MovieRequestDTO request = new MovieRequestDTO("Title", "Description", 120, LocalDate.now());
        MovieResponseDTO response = new MovieResponseDTO(1L, "Title", "Description", 120, LocalDate.now());
        when(movieService.addMovie(any(MovieRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void getAllMovies() throws Exception {
        MovieResponseDTO response = new MovieResponseDTO(1L, "Title", "Description", 120, LocalDate.now());
        when(movieService.getAllMovies()).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getMovieById() throws Exception {
        MovieResponseDTO response = new MovieResponseDTO(1L, "Title", "Description", 120, LocalDate.now());
        when(movieService.getMovieById(1L)).thenReturn(response);

        mockMvc.perform(get("/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void updateMovie() throws Exception {
        MovieRequestDTO request = new MovieRequestDTO("Updated Title", "Updated Description", 130, LocalDate.now());
        MovieResponseDTO response = new MovieResponseDTO(1L, "Updated Title", "Updated Description", 130, LocalDate.now());
        when(movieService.updateMovie(eq(1L), any(MovieRequestDTO.class))).thenReturn(response);

        mockMvc.perform(put("/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void deleteMovie() throws Exception {
        doNothing().when(movieService).deleteMovie(1L);

        mockMvc.perform(delete("/movies/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchMoviesByTitle() throws Exception {
        String title = "Inception";
        MovieResponseDTO response = new MovieResponseDTO(1L, "Inception", "A mind-bending thriller", 148, LocalDate.now());
        when(movieService.searchMoviesByTitle(title)).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/movies/search").param("title", title))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }
}
