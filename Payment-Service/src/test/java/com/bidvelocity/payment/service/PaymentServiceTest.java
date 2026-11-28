
package com.bidvelocity.payment.service;

import com.bidvelocity.payment.model.Payment;
import com.bidvelocity.payment.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        paymentService = new PaymentService(paymentRepository);
    }

    // Test 1: Successful payment
    @Test
    void testSuccessfulPayment() {

        Payment payment = new Payment();
        payment.setAuctionId(1L);
        payment.setUserId(101L);
        payment.setAmount(50000.0);

        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment result = paymentService.processPayment(payment);

        assertEquals("SUCCESS", result.getStatus());
        assertNotNull(result.getPaymentTime());

        verify(paymentRepository, times(1)).save(payment);
    }

    // Test 2: Missing auction ID
    @Test
    void testMissingAuctionId() {

        Payment payment = new Payment();
        payment.setUserId(101L);
        payment.setAmount(50000.0);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(payment)
        );

        assertEquals(
                "Auction ID is required",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // Test 3: Missing user ID
    @Test
    void testMissingUserId() {

        Payment payment = new Payment();
        payment.setAuctionId(1L);
        payment.setAmount(50000.0);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(payment)
        );

        assertEquals(
                "User ID is required",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // Test 4: Invalid payment amount
    @Test
    void testInvalidPaymentAmount() {

        Payment payment = new Payment();
        payment.setAuctionId(1L);
        payment.setUserId(101L);
        payment.setAmount(0.0);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(payment)
        );

        assertEquals(
                "Payment amount must be greater than zero",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // Test 5: Payment not found
    @Test
    void testPaymentNotFound() {

        when(paymentRepository.findById(100L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.getPayment(100L)
        );

        assertEquals(
                "Payment not found",
                exception.getMessage()
        );
    }
}
