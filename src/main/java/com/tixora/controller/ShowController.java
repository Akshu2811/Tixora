package com.tixora.controller;

import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.service.ShowService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping
@Validated
public class ShowController {
    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping("/shows")
    public ResponseEntity<ShowResponseDTO> addShow(@RequestBody @Valid ShowRequestDTO showRequestDTO) {
        ShowResponseDTO createdShow = showService.addShow(showRequestDTO);
        return new ResponseEntity<>(createdShow, HttpStatus.CREATED);
    }

    @GetMapping("/shows")
    public ResponseEntity<List<ShowResponseDTO>> getAllShows() {
        List<ShowResponseDTO> shows = showService.getAllShows();
        return new ResponseEntity<>(shows, HttpStatus.OK);
    }

    @GetMapping("/shows/movie/{movieId}")
    public ResponseEntity<List<ShowResponseDTO>> getShowsByMovieId(@PathVariable @Min(1) Long movieId) {
        List<ShowResponseDTO> shows = showService.findShowsByMovieId(movieId);
        return new ResponseEntity<>(shows, HttpStatus.OK);
    }

    @GetMapping("/shows/{id}")
    public ResponseEntity<ShowResponseDTO> getShowById(@PathVariable Long id) throws ShowNotFoundException {
        ShowResponseDTO show = showService.getShowById(id);
        return new ResponseEntity<>(show, HttpStatus.OK);
    }

    @PutMapping("/shows/{id}")
    public ResponseEntity<ShowResponseDTO> updateShow(@PathVariable Long id, @Valid @RequestBody ShowRequestDTO showRequestDTO) throws ShowNotFoundException {
        ShowResponseDTO updatedShow = showService.updateShow(id, showRequestDTO);
        return new ResponseEntity<>(updatedShow, HttpStatus.OK);
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<Void> deleteShow(@PathVariable Long id) throws ShowNotFoundException {
        showService.deleteShow(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
