package com.bidvelocity.payment.controller;

import com.bidvelocity.payment.model.Payment;
import com.bidvelocity.payment.service.PaymentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<?> processPayment(
            @RequestBody Payment payment) {

        try {

            Payment savedPayment =
                    paymentService.processPayment(payment);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedPayment);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPayment(
            @PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    paymentService.getPayment(id));

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }
}