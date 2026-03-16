package com.tixora.service;

import com.tixora.model.Booking;
import com.tixora.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void sendConfirmationEmail(User user, Booking booking) {
        logger.info("Sending confirmation email to {} for booking ID: {}", user.getEmail(), booking.getId());
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Booking Confirmation - Tixora");
            message.setText("Dear " + user.getName() + ",\n\nYour booking for the show '"
                    + booking.getShow().getMovie().getTitle() + "' is confirmed.\n\nBooking ID: " + booking.getId()
                    + "\nTotal Price: " + booking.getTotalPrice() + "\n\nThank you for using Tixora!");
            mailSender.send(message);
            logger.info("Successfully sent confirmation email for booking ID: {}", booking.getId());
        } catch (Exception e) {
            logger.error("Failed to send confirmation email for booking ID: {}", booking.getId(), e);
        }
    }
}
