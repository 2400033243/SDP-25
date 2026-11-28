package com.bidvelocity.payment.service;

import com.bidvelocity.payment.model.Payment;
import com.bidvelocity.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(Payment payment) {

        if (payment.getAuctionId() == null) {
            throw new RuntimeException("Auction ID is required");
        }

        if (payment.getUserId() == null) {
            throw new RuntimeException("User ID is required");
        }

        if (payment.getAmount() == null || payment.getAmount() <= 0) {
            throw new RuntimeException("Payment amount must be greater than zero");
        }

        payment.setStatus("SUCCESS");
        payment.setPaymentTime(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public Payment getPayment(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }
}
