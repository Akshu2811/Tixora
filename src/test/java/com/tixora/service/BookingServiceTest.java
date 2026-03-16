package com.tixora.service;

import com.tixora.dto.BookingConfirmationRequestDTO;
import com.tixora.dto.SeatLockRequestDTO;
import com.tixora.dto.SeatLockResponseDTO;
import com.tixora.exception.PaymentFailedException;
import com.tixora.exception.SeatLockExpiredException;
import com.tixora.dto.BookingResponseDTO;
import com.tixora.exception.BookingNotFoundException;
import com.tixora.exception.SeatUnavailableException;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.exception.UserNotFoundException;
import com.tixora.model.Booking;
import com.tixora.model.BookingStatus;
import com.tixora.model.Movie;
import com.tixora.model.Screen;
import com.tixora.model.Show;
import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.model.User;
import com.tixora.model.Seat;
import com.tixora.repository.BookingRepository;
import com.tixora.repository.ShowRepository;
import com.tixora.repository.ShowSeatRepository;
import com.tixora.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class BookingServiceTest {

    @MockBean
    private BookingRepository bookingRepository;

    @MockBean
    private ShowRepository showRepository;

    @MockBean
    private ShowSeatRepository showSeatRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PaymentService paymentService;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private BookingService bookingService;

    private User user;
    private Show show;
    private List<ShowSeat> showSeats;
    private List<Long> seatIds;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setMembershipLevel("GOLD");

        show = new Show();
        show.setId(1L);

        showSeats = new ArrayList<>();
        seatIds = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Seat seat = new Seat();
            seat.setId((long) i);
            ShowSeat showSeat = new ShowSeat();
            showSeat.setId((long) i);
            showSeat.setSeat(seat);
            showSeat.setShow(show);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeat.setPrice(100.0);
            showSeats.add(showSeat);
            seatIds.add((long) i);
        }
    }

    @Test
    void testCreateBooking_Success() throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException, PaymentFailedException {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllByIdInForUpdate(seatIds)).thenReturn(showSeats);
        when(paymentService.processCreditCardPayment(any(User.class), anyDouble())).thenReturn(true);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArguments()[0]);
        when(showSeatRepository.saveAll(any())).thenAnswer(i -> i.getArguments()[0]);

        Booking booking = bookingService.createBooking(1L, 1L, seatIds, "CREDIT_CARD");

        assertNotNull(booking);
        assertEquals(user, booking.getUser());
        assertEquals(show, booking.getShow());
        assertEquals(450.0, booking.getTotalPrice()); // 5 * 100 * 0.9
        verify(paymentService, times(1)).processCreditCardPayment(user, 450.0);
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(notificationService, times(1)).sendConfirmationEmail(user, booking);
        showSeats.forEach(seat -> assertEquals(ShowSeatStatus.BOOKED, seat.getStatus()));
    }

    @Test
    void testLockSeats_Success() throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        SeatLockRequestDTO request = new SeatLockRequestDTO();
        request.setUserId(1L);
        request.setShowId(1L);
        request.setSeatIds(seatIds);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(seatIds)).thenReturn(showSeats);

        SeatLockResponseDTO response = bookingService.lockSeats(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Seats locked successfully", response.getMessage());
        assertEquals(seatIds, response.getLockedSeatIds());
        showSeats.forEach(seat -> {
            assertEquals(ShowSeatStatus.LOCKED, seat.getStatus());
            assertNotNull(seat.getLockedAt());
            assertEquals(user.getId(), seat.getUserId());
        });
    }

    @Test
    void testLockSeats_SeatAlreadyLocked() {
        showSeats.get(2).setStatus(ShowSeatStatus.LOCKED);
        SeatLockRequestDTO request = new SeatLockRequestDTO();
        request.setUserId(1L);
        request.setShowId(1L);
        request.setSeatIds(seatIds);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(seatIds)).thenReturn(showSeats);

        Exception exception = assertThrows(SeatUnavailableException.class, () -> {
            bookingService.lockSeats(request);
        });

        assertTrue(exception.getMessage().contains("is not available"));
    }

    @Test
    void testLockSeats_SeatAlreadyBooked() {
        showSeats.get(2).setStatus(ShowSeatStatus.BOOKED);
        SeatLockRequestDTO request = new SeatLockRequestDTO();
        request.setUserId(1L);
        request.setShowId(1L);
        request.setSeatIds(seatIds);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(seatIds)).thenReturn(showSeats);

        Exception exception = assertThrows(SeatUnavailableException.class, () -> {
            bookingService.lockSeats(request);
        });

        assertTrue(exception.getMessage().contains("is not available"));
    }

    @Test
    void testConfirmBooking_Success() throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        BookingConfirmationRequestDTO request = new BookingConfirmationRequestDTO();
        request.setUserId(1);
        request.setShowId(1);
        request.setSeatIds(seatIds.stream().map(Long::intValue).collect(Collectors.toList()));

        for (ShowSeat seat : showSeats) {
            seat.setStatus(ShowSeatStatus.LOCKED);
            seat.setLockedAt(LocalDateTime.now());
            seat.setUserId(1L);
        }

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(anyList())).thenReturn(showSeats);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArguments()[0]);

        Booking booking = bookingService.confirmBooking(request);

        assertNotNull(booking);
        assertEquals(user, booking.getUser());
        assertEquals(show, booking.getShow());
        assertEquals(500.0, booking.getTotalPrice());
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(notificationService, times(1)).sendConfirmationEmail(any(User.class), any(Booking.class));
        showSeats.forEach(seat -> assertEquals(ShowSeatStatus.BOOKED, seat.getStatus()));
    }

    @Test
    void testConfirmBooking_SeatNotLocked() {
        BookingConfirmationRequestDTO request = new BookingConfirmationRequestDTO();
        request.setUserId(1);
        request.setShowId(1);
        request.setSeatIds(seatIds.stream().map(Long::intValue).collect(Collectors.toList()));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(anyList())).thenReturn(showSeats);

        Exception exception = assertThrows(SeatUnavailableException.class, () -> {
            bookingService.confirmBooking(request);
        });

        assertTrue(exception.getMessage().contains("is not locked"));
    }

    @Test
    void testConfirmBooking_SeatLockExpired() {
        BookingConfirmationRequestDTO request = new BookingConfirmationRequestDTO();
        request.setUserId(1);
        request.setShowId(1);
        request.setSeatIds(seatIds.stream().map(Long::intValue).collect(Collectors.toList()));

        for (ShowSeat seat : showSeats) {
            seat.setStatus(ShowSeatStatus.LOCKED);
            seat.setLockedAt(LocalDateTime.now().minusMinutes(10));
            seat.setUserId(1L);
        }

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(anyList())).thenReturn(showSeats);

        Exception exception = assertThrows(SeatLockExpiredException.class, () -> {
            bookingService.confirmBooking(request);
        });

        assertTrue(exception.getMessage().contains("lock has expired"));
    }

    @Test
    void testConfirmBooking_SeatLockedByAnotherUser() {
        BookingConfirmationRequestDTO request = new BookingConfirmationRequestDTO();
        request.setUserId(1);
        request.setShowId(1);
        request.setSeatIds(seatIds.stream().map(Long::intValue).collect(Collectors.toList()));

        for (ShowSeat seat : showSeats) {
            seat.setStatus(ShowSeatStatus.LOCKED);
            seat.setLockedAt(LocalDateTime.now());
            seat.setUserId(2L); // Locked by another user
        }

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(showSeatRepository.findAllById(anyList())).thenReturn(showSeats);

        Exception exception = assertThrows(SeatUnavailableException.class, () -> {
            bookingService.confirmBooking(request);
        });

        assertTrue(exception.getMessage().contains("is locked by another user"));
    }

    @Test
    void testGetBookingById_Success() throws BookingNotFoundException {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setShow(show);
        booking.setTotalPrice(500.0);
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        Movie movie = new Movie();
        movie.setTitle("Movie Title");
        show.setMovie(movie);

        Screen screen = new Screen();
        screen.setName("Screen 1");
        show.setScreen(screen);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(showSeatRepository.findAllByBooking(booking)).thenReturn(showSeats);

        BookingResponseDTO responseDTO = bookingService.getBookingById(1L);

        assertNotNull(responseDTO);
        assertEquals(1L, responseDTO.getBookingId());
        assertEquals("Movie Title", responseDTO.getShowTitle());
        assertEquals("Screen 1", responseDTO.getScreenName());
        assertEquals(500.0, responseDTO.getTotalAmount());
        assertEquals(BookingStatus.CONFIRMED, responseDTO.getBookingStatus());
        assertEquals(5, responseDTO.getSeats().size());
    }

    @Test
    void testGetBookingById_NotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> {
            bookingService.getBookingById(1L);
        });
    }
}
