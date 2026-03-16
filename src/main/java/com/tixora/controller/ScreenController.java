package com.tixora.controller;

import com.tixora.dto.ScreenRequestDTO;
import com.tixora.dto.ScreenResponseDTO;
import com.tixora.dto.SeatDTO;
import com.tixora.service.ScreenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/screens")
public class ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @PostMapping
    public ResponseEntity<ScreenResponseDTO> createScreen(@RequestBody ScreenRequestDTO screenRequestDTO) {
        ScreenResponseDTO createdScreen = screenService.createScreen(screenRequestDTO);
        return new ResponseEntity<>(createdScreen, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ScreenResponseDTO>> getAllScreens() {
        List<ScreenResponseDTO> screens = screenService.findAllScreens();
        return new ResponseEntity<>(screens, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponseDTO> getScreenById(@PathVariable Long id) {
        ScreenResponseDTO screen = screenService.findScreenById(id);
        return new ResponseEntity<>(screen, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScreenResponseDTO> updateScreen(@PathVariable Long id, @RequestBody ScreenRequestDTO screenRequestDTO) {
        ScreenResponseDTO updatedScreen = screenService.updateScreen(id, screenRequestDTO);
        return new ResponseEntity<>(updatedScreen, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScreen(@PathVariable Long id) {
        screenService.deleteScreen(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/{screenId}/seats")
    public ResponseEntity<Void> addSeatsToScreen(@PathVariable Long screenId, @RequestBody List<SeatDTO> seats) {
        screenService.addSeats(screenId, seats);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
