package com.tixora.service;

import com.tixora.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    public boolean processCreditCardPayment(User user, double amount) {
        logger.info("Processing credit card payment for user ID: {}, amount: {}", user.getId(), amount);
        // Simulate payment processing
        logger.info("Credit card payment successful for user ID: {}", user.getId());
        return true;
    }

    public boolean processUPIPayment(User user, double amount) {
        logger.info("Processing UPI payment for user ID: {}, amount: {}", user.getId(), amount);
        // Simulate payment processing
        logger.info("UPI payment successful for user ID: {}", user.getId());
        return true;
    }
}
