package com.tixora.service;

import com.tixora.model.*;
import com.tixora.repository.*;
import com.tixora.exception.SeatUnavailableException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional(propagation = Propagation.NOT_SUPPORTED) // Each thread needs its own transaction
public class BookingConcurrencyTest {

    private static final Logger logger = LoggerFactory.getLogger(BookingConcurrencyTest.class);
    private static final int CONCURRENT_REQUESTS = 10;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private ShowSeatRepository showSeatRepository;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private ScreenRepository screenRepository;
    @Autowired
    private TheatreRepository theatreRepository;
    @Autowired
    private SeatRepository seatRepository;

    @MockBean
    private PaymentService paymentService;
    @MockBean
    private NotificationService notificationService;

    private User testUser;
    private Show testShow;
    private ShowSeat contestableSeat;

    @BeforeAll
    void setup() {
        // Mock payment service to always succeed
        when(paymentService.processCreditCardPayment(any(User.class), anyDouble())).thenReturn(true);

        // Create test data
        testUser = userRepository.save(new User("testUser", "password", "test@tixora.com", "GOLD"));

        Theatre theatre = theatreRepository.save(new Theatre("Test Theatre", "Test City"));
        Screen screen = screenRepository.save(new Screen("Screen 1", theatre));
        Movie movie = movieRepository.save(new Movie("Test Movie", "A movie about tests."));
        testShow = showRepository.save(new Show(movie, screen, LocalDateTime.now().plusHours(2), 120));

        List<Seat> seats = IntStream.range(1, 6)
                .mapToObj(i -> seatRepository.save(new Seat("A" + i, SeatType.REGULAR, screen)))
                .collect(Collectors.toList());

        List<ShowSeat> showSeats = seats.stream()
                .map(seat -> new ShowSeat(testShow, seat, ShowSeatStatus.AVAILABLE, 100.0))
                .collect(Collectors.toList());
        
        showSeatRepository.saveAll(showSeats);
        contestableSeat = showSeats.get(0); // All threads will try to book this seat
    }

    @Test
    void testCreateBooking_concurrency() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_REQUESTS);
        CountDownLatch startLatch = new CountDownLatch(1);
        ConcurrentLinkedQueue<Booking> successfulBookings = new ConcurrentLinkedQueue<>();
        ConcurrentLinkedQueue<Exception> failedBookings = new ConcurrentLinkedQueue<>();

        for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for the signal to start
                    Booking booking = bookingService.createBooking(
                            testUser.getId(),
                            testShow.getId(),
                            Collections.singletonList(contestableSeat.getId()),
                            "CREDIT_CARD"
                    );
                    successfulBookings.add(booking);
                    logger.info("Thread {} successfully booked seat {}", Thread.currentThread().getName(), contestableSeat.getId());
                } catch (Exception e) {
                    failedBookings.add(e);
                    logger.error("Thread {} failed to book seat {}: {}", Thread.currentThread().getName(), contestableSeat.getId(), e.getMessage());
                }
            });
        }

        startLatch.countDown(); // Signal all threads to start at once
        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Threads did not finish in time");

        // --- Assertions ---
        logger.info("Successful bookings: {}", successfulBookings.size());
        logger.info("Failed bookings: {}", failedBookings.size());

        failedBookings.forEach(e -> logger.error("Failure reason: ", e));

        assertEquals(1, successfulBookings.size(), "Exactly one booking should have succeeded.");
        assertEquals(CONCURRENT_REQUESTS - 1, failedBookings.size(), "All other bookings should have failed.");

        boolean allFailuresAreSeatUnavailable = failedBookings.stream()
                .allMatch(e -> e instanceof SeatUnavailableException);
        assertTrue(allFailuresAreSeatUnavailable, "All failures should be due to SeatUnavailableException.");
    }
}
