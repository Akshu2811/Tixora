package com.tixora.controller;

import com.tixora.dto.BookingRequestDTO;
import com.tixora.dto.BookingResponseDTO;
import com.tixora.dto.BookingConfirmationRequestDTO;
import com.tixora.dto.SeatLockRequestDTO;
import com.tixora.dto.SeatLockResponseDTO;
import com.tixora.exception.BookingNotFoundException;
import com.tixora.exception.PaymentFailedException;
import com.tixora.exception.SeatUnavailableException;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.exception.UserNotFoundException;
import com.tixora.model.Booking;
import com.tixora.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/create")
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody BookingRequestDTO bookingRequest)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException, PaymentFailedException {
        Booking booking = bookingService.createBooking(
                bookingRequest.getUserId(),
                bookingRequest.getShowId(),
                bookingRequest.getSeatIds(),
                bookingRequest.getPaymentMethod());

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(booking.getId());
        responseDTO.setUserId(booking.getUser().getId());
        responseDTO.setShowId(booking.getShow().getId());
        responseDTO.setTotalAmount(booking.getTotalPrice());
        responseDTO.setBookingStatus(booking.getBookingStatus());

        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping("/lock")
    public ResponseEntity<SeatLockResponseDTO> lockSeats(@Valid @RequestBody SeatLockRequestDTO seatLockRequestDTO)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        SeatLockResponseDTO seatLockResponse = bookingService.lockSeats(seatLockRequestDTO);
        return ResponseEntity.ok(seatLockResponse);
    }

    @PostMapping("/confirm")
    public ResponseEntity<BookingResponseDTO> confirmBooking(
            @Valid @RequestBody BookingConfirmationRequestDTO bookingConfirmationRequestDTO)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        Booking booking = bookingService.confirmBooking(bookingConfirmationRequestDTO);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(booking.getId());
        responseDTO.setUserId(booking.getUser().getId());
        responseDTO.setShowId(booking.getShow().getId());
        responseDTO.setTotalAmount(booking.getTotalPrice());
        responseDTO.setBookingStatus(booking.getBookingStatus());

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable Long id) throws BookingNotFoundException {
        BookingResponseDTO bookingResponseDTO = bookingService.getBookingById(id);
        return ResponseEntity.ok(bookingResponseDTO);
    }
}
