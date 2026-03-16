package com.tixora.service;

import com.tixora.dto.TheatreRequestDTO;
import com.tixora.dto.TheatreResponseDTO;
import com.tixora.exception.TheatreNotFoundException;
import com.tixora.model.Theatre;
import com.tixora.repository.TheatreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TheatreServiceTest {

    @Mock
    private TheatreRepository theatreRepository;

    @InjectMocks
    private TheatreService theatreService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAll() {
        Theatre theatre = new Theatre("Theatre 1", "City 1");
        when(theatreRepository.findAll()).thenReturn(Collections.singletonList(theatre));

        List<TheatreResponseDTO> result = theatreService.findAll();

        assertEquals(1, result.size());
        verify(theatreRepository, times(1)).findAll();
    }

    @Test
    void findById() {
        Theatre theatre = new Theatre("Theatre 1", "City 1");
        theatre.setId(1L);
        when(theatreRepository.findById(1L)).thenReturn(Optional.of(theatre));

        TheatreResponseDTO result = theatreService.findById(1L);

        assertEquals("Theatre 1", result.getName());
        verify(theatreRepository, times(1)).findById(1L);
    }

    @Test
    void findById_notFound() {
        when(theatreRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TheatreNotFoundException.class, () -> theatreService.findById(1L));
        verify(theatreRepository, times(1)).findById(1L);
    }

    @Test
    void save() {
        TheatreRequestDTO request = new TheatreRequestDTO("Theatre 1", "City 1");
        Theatre theatre = new Theatre("Theatre 1", "City 1");
        theatre.setId(1L);
        when(theatreRepository.save(any(Theatre.class))).thenReturn(theatre);

        TheatreResponseDTO result = theatreService.save(request);

        assertEquals("Theatre 1", result.getName());
        verify(theatreRepository, times(1)).save(any(Theatre.class));
    }

    @Test
    void update() {
        TheatreRequestDTO request = new TheatreRequestDTO("Updated Theatre", "Updated City");
        Theatre existingTheatre = new Theatre("Theatre 1", "City 1");
        existingTheatre.setId(1L);
        when(theatreRepository.findById(1L)).thenReturn(Optional.of(existingTheatre));
        when(theatreRepository.save(any(Theatre.class))).thenAnswer(i -> i.getArguments()[0]);

        TheatreResponseDTO result = theatreService.update(1L, request);

        assertEquals("Updated Theatre", result.getName());
        assertEquals("Updated City", result.getCity());
        verify(theatreRepository, times(1)).findById(1L);
        verify(theatreRepository, times(1)).save(any(Theatre.class));
    }

    @Test
    void update_notFound() {
        TheatreRequestDTO request = new TheatreRequestDTO("Updated Theatre", "Updated City");
        when(theatreRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TheatreNotFoundException.class, () -> theatreService.update(1L, request));
        verify(theatreRepository, times(1)).findById(1L);
        verify(theatreRepository, never()).save(any(Theatre.class));
    }

    @Test
    void deleteById() {
        when(theatreRepository.existsById(1L)).thenReturn(true);
        doNothing().when(theatreRepository).deleteById(1L);

        theatreService.deleteById(1L);

        verify(theatreRepository, times(1)).existsById(1L);
        verify(theatreRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_notFound() {
        when(theatreRepository.existsById(1L)).thenReturn(false);

        assertThrows(TheatreNotFoundException.class, () -> theatreService.deleteById(1L));
        verify(theatreRepository, times(1)).existsById(1L);
        verify(theatreRepository, never()).deleteById(1L);
    }
}
