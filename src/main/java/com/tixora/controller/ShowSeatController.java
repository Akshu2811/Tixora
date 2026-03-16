package com.tixora.controller;

import com.tixora.dto.SeatDTO;
import com.tixora.service.ShowSeatService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shows/{showId}/seats")
public class ShowSeatController {
    private final ShowSeatService showSeatService;

    public ShowSeatController(ShowSeatService showSeatService) {
        this.showSeatService = showSeatService;
    }

    @GetMapping
    public ResponseEntity<List<SeatDTO>> getSeatsByShowId(@PathVariable Long showId) {
        List<SeatDTO> seats = showSeatService.getSeatsByShowId(showId);
        return new ResponseEntity<>(seats, HttpStatus.OK);
    }
}
