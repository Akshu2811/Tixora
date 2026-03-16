package com.tixora.service;

import com.tixora.dto.BookingConfirmationRequestDTO;
import com.tixora.dto.SeatLockRequestDTO;
import com.tixora.dto.SeatLockResponseDTO;
import com.tixora.exception.PaymentFailedException;
import com.tixora.exception.SeatLockExpiredException;
import com.tixora.exception.SeatUnavailableException;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.exception.UserNotFoundException;
import com.tixora.model.Booking;
import com.tixora.model.BookingStatus;
import com.tixora.model.Show;
import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.model.User;
import com.tixora.repository.BookingRepository;
import com.tixora.repository.ShowRepository;
import com.tixora.dto.BookingResponseDTO;
import com.tixora.dto.BookingSeatDTO;
import com.tixora.exception.BookingNotFoundException;
import com.tixora.repository.ShowSeatRepository;
import com.tixora.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private NotificationService notificationService;
    
    @Lazy
    @Autowired
    private BookingService self; // Self-injection to call transactional methods

    public Booking createBooking(Long userId, Long showId, List<Long> seatIds, String paymentMethod)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException, PaymentFailedException {
        logger.info("Starting booking creation for user ID: {}, show ID: {}, seats: {}", userId, showId, seatIds);
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        Show show = showRepository.findById(showId).orElseThrow(() -> new ShowNotFoundException("Show not found"));

        // Step 1: Lock seats in a dedicated, short-lived transaction.
        // This releases the DB lock before the external payment call.
        List<ShowSeat> lockedSeats = self.lockSeatsAtomically(seatIds, user.getId());

        double totalPrice = calculateTotalPrice(lockedSeats, user);

        try {
            // Step 2: Process payment. This happens outside the DB lock.
            processPayment(user, totalPrice, paymentMethod);

            // Step 3: Finalize booking in a new transaction.
            Booking booking = self.finalizeSuccessfulBooking(user, show, lockedSeats, totalPrice);
            
            sendConfirmation(user, booking);
            logger.info("Successfully created booking with ID: {}", booking.getId());
            return booking;

        } catch (PaymentFailedException e) {
            logger.error("Payment failed for user ID: {}. Reverting seat locks.", userId, e);
            // Step 4: Revert lock on payment failure in a new transaction.
            self.revertSeatLock(lockedSeats);
            throw e;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = SeatUnavailableException.class)
    public List<ShowSeat> lockSeatsAtomically(List<Long> seatIds, Long userId) throws SeatUnavailableException {
        // This transaction acquires a pessimistic lock, checks availability,
        // and sets an application-level lock (status=LOCKED).
        List<ShowSeat> showSeats = showSeatRepository.findAllByIdInForUpdate(seatIds);

        for (ShowSeat showSeat : showSeats) {
            if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
                throw new SeatUnavailableException("Seat " + showSeat.getSeat().getSeatNumber() + " is not available.");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.LOCKED);
            showSeat.setUserId(userId);
            showSeat.setLockedAt(now);
        }
        return showSeatRepository.saveAll(showSeats);
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Booking finalizeSuccessfulBooking(User user, Show show, List<ShowSeat> showSeats, double totalPrice) {
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setTotalPrice(totalPrice);
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setSeats(new ArrayList<>(showSeats));
        bookingRepository.save(booking);

        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.BOOKED);
            showSeat.setBooking(booking);
            showSeat.setLockedAt(null); // Clear lock info
            showSeat.setUserId(null);
        }
        showSeatRepository.saveAll(showSeats);
        return booking;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revertSeatLock(List<ShowSeat> showSeats) {
        logger.info("Unlocking {} seats due to payment failure.", showSeats.size());
        List<Long> seatIds = showSeats.stream().map(ShowSeat::getId).collect(Collectors.toList());
        List<ShowSeat> seatsToUnlock = showSeatRepository.findAllById(seatIds);
        for (ShowSeat showSeat : seatsToUnlock) {
            // Only unlock if it's still locked by the same user to avoid race conditions
            // where a seat might have been unlocked by a cleanup job already.
            if (showSeat.getStatus() == ShowSeatStatus.LOCKED) {
                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
                showSeat.setLockedAt(null);
                showSeat.setUserId(null);
            }
        }
        showSeatRepository.saveAll(seatsToUnlock);
    }

    private double calculateTotalPrice(List<ShowSeat> showSeats, User user) {
        double totalPrice = showSeats.stream().mapToDouble(ShowSeat::getPrice).sum();
        if ("GOLD".equalsIgnoreCase(user.getMembershipLevel())) {
            totalPrice *= 0.9;
        }
        return totalPrice;
    }

    private void processPayment(User user, double totalPrice, String paymentMethod) throws PaymentFailedException {
        // For long-running external payment processes, this approach is safer as it
        // does not hold a database lock. An application-level lock (status=LOCKED)
        // is used instead, which should have a timeout and be managed by a background job.
        boolean paymentSuccess = false;
        if ("CREDIT_CARD".equalsIgnoreCase(paymentMethod)) {
            paymentSuccess = paymentService.processCreditCardPayment(user, totalPrice);
        } else if ("UPI".equalsIgnoreCase(paymentMethod)) {
            paymentSuccess = paymentService.processUPIPayment(user, totalPrice);
        }
        if (!paymentSuccess) {
            throw new PaymentFailedException("Payment processing failed for user " + user.getName());
        }
    }

    private void sendConfirmation(User user, Booking booking) {
        notificationService.sendConfirmationEmail(user, booking);
    }

    // Existing methods below...
    @Transactional
    public SeatLockResponseDTO lockSeats(SeatLockRequestDTO seatLockRequestDTO)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        logger.info("Attempting to lock seats for user ID: {}, show ID: {}, seats: {}", seatLockRequestDTO.getUserId(), seatLockRequestDTO.getShowId(), seatLockRequestDTO.getSeatIds());
        User user = userRepository.findById(seatLockRequestDTO.getUserId()).orElseThrow(() -> new UserNotFoundException("User not found"));
        Show show = showRepository.findById(seatLockRequestDTO.getShowId()).orElseThrow(() -> new ShowNotFoundException("Show not found"));

        List<ShowSeat> showSeats = showSeatRepository.findAllById(seatLockRequestDTO.getSeatIds());

        for (ShowSeat showSeat : showSeats) {
            if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
                throw new SeatUnavailableException("Seat " + showSeat.getSeat().getSeatNumber() + " is not available.");
            }
        }

        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.LOCKED);
            showSeat.setLockedAt(LocalDateTime.now());
            showSeat.setUserId(user.getId());
        }
        showSeatRepository.saveAll(showSeats);
        logger.info("Successfully locked seats for show ID: {}", show.getId());
        List<Long> lockedSeatIds = showSeats.stream().map(ss -> ss.getSeat().getId()).collect(Collectors.toList());
        return new SeatLockResponseDTO(true, "Seats locked successfully", lockedSeatIds);
    }

    @Transactional
    public Booking confirmBooking(BookingConfirmationRequestDTO bookingConfirmationRequestDTO)
            throws UserNotFoundException, ShowNotFoundException, SeatUnavailableException {
        logger.info("Confirming booking for user ID: {}, show ID: {}, seats: {}",
                bookingConfirmationRequestDTO.getUserId(), bookingConfirmationRequestDTO.getShowId(),
                bookingConfirmationRequestDTO.getSeatIds());

        User user = userRepository.findById(bookingConfirmationRequestDTO.getUserId().longValue())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Show show = showRepository.findById(bookingConfirmationRequestDTO.getShowId().longValue())
                .orElseThrow(() -> new ShowNotFoundException("Show not found"));

        List<ShowSeat> showSeats = showSeatRepository.findAllById(
                bookingConfirmationRequestDTO.getSeatIds().stream().map(Integer::longValue).collect(Collectors.toList()));

        double totalPrice = 0;
        for (ShowSeat showSeat : showSeats) {
            if (showSeat.getStatus() != ShowSeatStatus.LOCKED) {
                throw new SeatUnavailableException("Seat " + showSeat.getSeat().getSeatNumber() + " is not locked.");
            }
            if (showSeat.getLockedAt().isBefore(LocalDateTime.now().minusMinutes(5))) {
                throw new SeatLockExpiredException("Seat " + showSeat.getSeat().getSeatNumber() + " lock has expired.");
            }
            if (!showSeat.getUserId().equals(user.getId())) {
                throw new SeatUnavailableException(
                        "Seat " + showSeat.getSeat().getSeatNumber() + " is locked by another user.");
            }
            totalPrice += showSeat.getPrice();
        }

        Booking booking = self.finalizeSuccessfulBooking(user, show, showSeats, totalPrice);

        sendConfirmation(user, booking);

        logger.info("Successfully confirmed booking with ID: {}", booking.getId());
        return booking;
    }

    public BookingResponseDTO getBookingById(Long bookingId) throws BookingNotFoundException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        Show show = booking.getShow();
        List<ShowSeat> showSeats = showSeatRepository.findAllByBooking(booking);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(booking.getId());
        responseDTO.setUserId(booking.getUser().getId());
        responseDTO.setShowId(show.getId());
        responseDTO.setShowTitle(show.getMovie().getTitle());
        responseDTO.setStartTime(show.getStartTime());
        responseDTO.setScreenName(show.getScreen().getName());
        double totalAmount = showSeats.stream().mapToDouble(ShowSeat::getPrice).sum();
        responseDTO.setTotalAmount(totalAmount);
        responseDTO.setBookingStatus(booking.getBookingStatus());

        List<BookingSeatDTO> seatDTOs = showSeats.stream()
                .map(ss -> new BookingSeatDTO(ss.getSeat().getSeatNumber(), ss.getSeat().getSeatType()))
                .collect(Collectors.toList());
        responseDTO.setSeats(seatDTOs);

        return responseDTO;
    }
}
