package com.tixora.controller;

import com.tixora.dto.TheatreRequestDTO;
import com.tixora.dto.TheatreResponseDTO;
import com.tixora.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @GetMapping
    public List<TheatreResponseDTO> getAllTheatres() {
        return theatreService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheatreResponseDTO> getTheatreById(@PathVariable Long id) {
        return ResponseEntity.ok(theatreService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TheatreResponseDTO> createTheatre(@Valid @RequestBody TheatreRequestDTO theatreRequestDTO) {
        TheatreResponseDTO createdTheatre = theatreService.save(theatreRequestDTO);
        return new ResponseEntity<>(createdTheatre, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TheatreResponseDTO> updateTheatre(@PathVariable Long id, @Valid @RequestBody TheatreRequestDTO theatreRequestDTO) {
        return ResponseEntity.ok(theatreService.update(id, theatreRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTheatre(@PathVariable Long id) {
        theatreService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
