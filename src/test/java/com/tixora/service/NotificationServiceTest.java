package com.tixora.service;

import com.tixora.model.Booking;
import com.tixora.model.Movie;
import com.tixora.model.Show;
import com.tixora.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    public void testSendConfirmationEmail() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setName("Test User");

        Movie movie = new Movie();
        movie.setTitle("Test Movie");

        Show show = new Show();
        show.setMovie(movie);

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setShow(show);
        booking.setTotalPrice(100.0);

        notificationService.sendConfirmationEmail(user, booking);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo("test@example.com");
        message.setSubject("Booking Confirmation - Tixora");
        message.setText("Dear Test User,\n\nYour booking for the show 'Test Movie' is confirmed.\n\nBooking ID: 1\nTotal Price: 100.0\n\nThank you for using Tixora!");

        verify(mailSender).send(message);
    }
}
