package com.tixora.service;

import com.tixora.dto.MovieRequestDTO;
import com.tixora.dto.MovieResponseDTO;
import com.tixora.exception.MovieNotFoundException;
import com.tixora.model.Movie;
import com.tixora.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MovieServiceTest {

    @InjectMocks
    private MovieService movieService;

    @Mock
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addMovie() {
        MovieRequestDTO request = new MovieRequestDTO("Title", "Description", 120, LocalDate.now());
        Movie movie = new Movie(1L, "Title", "Description", 120, LocalDate.now());
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        MovieResponseDTO response = movieService.addMovie(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void deleteMovie_shouldDeleteMovie() {
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        doNothing().when(movieRepository).deleteById(movieId);

        movieService.deleteMovie(movieId);

        verify(movieRepository, times(1)).deleteById(movieId);
    }

    @Test
    void searchMoviesByTitle_shouldReturnMatchingMovies() {
        String title = "Inception";
        Movie movie1 = new Movie(1L, "Inception", "A mind-bending thriller", 148, LocalDate.now());
        List<Movie> movies = Collections.singletonList(movie1);
        when(movieRepository.findByTitleContainingIgnoreCase(title)).thenReturn(movies);

        List<MovieResponseDTO> result = movieService.searchMoviesByTitle(title);

        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase(title);
    }

    @Test
    void getMovieById() {
        Movie movie = new Movie(1L, "Title", "Description", 120, LocalDate.now());
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        MovieResponseDTO response = movieService.getMovieById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void getMovieById_NotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(1L));
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void updateMovie() {
        MovieRequestDTO request = new MovieRequestDTO("Updated Title", "Updated Description", 130, LocalDate.now());
        Movie movie = new Movie(1L, "Title", "Description", 120, LocalDate.now());
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        MovieResponseDTO response = movieService.updateMovie(1L, request);

        assertNotNull(response);
        assertEquals("Updated Title", response.getTitle());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void updateMovie_NotFound() {
        MovieRequestDTO request = new MovieRequestDTO("Updated Title", "Updated Description", 130, LocalDate.now());
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.updateMovie(1L, request));
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, never()).save(any(Movie.class));
    }

    @Test
    void deleteMovie() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        doNothing().when(movieRepository).deleteById(1L);

        movieService.deleteMovie(1L);

        verify(movieRepository, times(1)).existsById(1L);
        verify(movieRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteMovie_NotFound() {
        when(movieRepository.existsById(1L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(1L));
        verify(movieRepository, times(1)).existsById(1L);
        verify(movieRepository, never()).deleteById(1L);
    }
}
