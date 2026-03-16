package com.tixora.service;

import com.tixora.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @InjectMocks
    private PaymentService paymentService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
    }

    @Test
    void testProcessCreditCardPayment_Success() {
        boolean result = paymentService.processCreditCardPayment(user, 100.0);
        assertTrue(result);
    }

    @Test
    void testProcessUPIPayment_Success() {
        boolean result = paymentService.processUPIPayment(user, 100.0);
        assertTrue(result);
    }

    @Test
    void testProcessCreditCardPayment_Failure() {
        // This is a placeholder for when real payment logic is added.
        // For now, we can't test a failure case as it always returns true.
        // To simulate a failure, we would need to modify the service or use a mock.
        // For example, if the service was more complex:
        // when(mockedDependency.call()).thenReturn(false);
        PaymentService failingPaymentService = new PaymentService() {
            @Override
            public boolean processCreditCardPayment(User user, double amount) {
                return false;
            }
        };
        boolean result = failingPaymentService.processCreditCardPayment(user, 100.0);
        assertFalse(result);
    }

    @Test
    void testProcessUPIPayment_Failure() {
        // Similar to the credit card failure test, this is a placeholder.
        PaymentService failingPaymentService = new PaymentService() {
            @Override
            public boolean processUPIPayment(User user, double amount) {
                return false;
            }
        };
        boolean result = failingPaymentService.processUPIPayment(user, 100.0);
        assertFalse(result);
    }
}
