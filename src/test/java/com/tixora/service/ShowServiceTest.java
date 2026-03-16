package com.tixora.service;

import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.exception.MovieNotFoundException;
import com.tixora.exception.ScreenNotFoundException;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.model.Movie;
import com.tixora.model.Screen;
import com.tixora.model.Show;
import com.tixora.model.Theatre;
import com.tixora.model.Seat;
import com.tixora.repository.MovieRepository;
import com.tixora.repository.ScreenRepository;
import com.tixora.repository.SeatRepository;
import com.tixora.repository.ShowRepository;
import com.tixora.repository.ShowSeatRepository;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShowServiceTest {

    @Mock
    private ShowRepository showRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private ScreenRepository screenRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private ShowSeatRepository showSeatRepository;

    @InjectMocks
    private ShowService showService;

    private Movie movie;
    private Screen screen;
    private Show show;
    private ShowRequestDTO showRequestDTO;
    private Theatre theatre;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Test Movie");

        theatre = new Theatre();
        theatre.setId(1L);
        theatre.setName("Test Theatre");

        screen = new Screen();
        screen.setId(1L);
        screen.setName("Screen 1");
        screen.setTheatre(theatre);

        show = new Show(movie, screen, 150.0, LocalDateTime.now());
        show.setId(1L);

        showRequestDTO = new ShowRequestDTO();
        showRequestDTO.setMovieId(1L);
        showRequestDTO.setScreenId(1L);
        showRequestDTO.setPricePerSeat(150.0);
        showRequestDTO.setStartTime(LocalDateTime.now());
    }

    @Test
    void testAddShow() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(screenRepository.findById(1L)).thenReturn(Optional.of(screen));
        when(showRepository.save(any(Show.class))).thenReturn(show);
        when(seatRepository.findByScreenId(1L)).thenReturn(Arrays.asList(new Seat(), new Seat()));

        ShowResponseDTO result = showService.addShow(showRequestDTO);

        assertNotNull(result);
        assertEquals(show.getId(), result.getId());
        assertEquals(movie.getId(), result.getMovieId());
        assertEquals(screen.getId(), result.getScreenId());
        assertEquals(theatre.getName(), result.getTheatreName());
        verify(showRepository, times(1)).save(any(Show.class));
        verify(showSeatRepository, times(2)).save(any());
    }

    @Test
    void testAddShow_MovieNotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> showService.addShow(showRequestDTO));
    }

    @Test
    void testAddShow_ScreenNotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(screenRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ScreenNotFoundException.class, () -> showService.addShow(showRequestDTO));
    }

    @Test
    void testGetAllShows() {
        when(showRepository.findAll()).thenReturn(Collections.singletonList(show));
        List<ShowResponseDTO> result = showService.getAllShows();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void testGetShowById() throws ShowNotFoundException {
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        ShowResponseDTO result = showService.getShowById(1L);
        assertNotNull(result);
        assertEquals(show.getId(), result.getId());
    }

    @Test
    void testGetShowById_NotFound() {
        when(showRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ShowNotFoundException.class, () -> showService.getShowById(1L));
    }

    @Test
    void testUpdateShow() throws ShowNotFoundException {
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(screenRepository.findById(1L)).thenReturn(Optional.of(screen));
        when(showRepository.save(any(Show.class))).thenReturn(show);

        ShowResponseDTO result = showService.updateShow(1L, showRequestDTO);

        assertNotNull(result);
        assertEquals(theatre.getName(), result.getTheatreName());
        verify(showRepository, times(1)).save(any(Show.class));
    }

    @Test
    void testUpdateShow_NotFound() {
        when(showRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ShowNotFoundException.class, () -> showService.updateShow(1L, showRequestDTO));
    }

    @Test
    void testDeleteShow() throws ShowNotFoundException {
        when(showRepository.existsById(1L)).thenReturn(true);
        doNothing().when(showRepository).deleteById(1L);
        showService.deleteShow(1L);
        verify(showRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteShow_NotFound() {
        when(showRepository.existsById(1L)).thenReturn(false);
        assertThrows(ShowNotFoundException.class, () -> showService.deleteShow(1L));
    }

    @Test
    void testFindShowsByMovieId() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(showRepository.findByMovieId(1L)).thenReturn(Collections.singletonList(show));

        List<ShowResponseDTO> result = showService.findShowsByMovieId(1L);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(show.getId(), result.get(0).getId());
    }

    @Test
    void testFindShowsByMovieId_MovieNotFound() {
        when(movieRepository.existsById(1L)).thenReturn(false);
        assertThrows(MovieNotFoundException.class, () -> showService.findShowsByMovieId(1L));
    }

    @Test
    void testFindShowsByMovieId_NoShowsFound() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(showRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        List<ShowResponseDTO> result = showService.findShowsByMovieId(1L);

        assertTrue(result.isEmpty());
    }
}
