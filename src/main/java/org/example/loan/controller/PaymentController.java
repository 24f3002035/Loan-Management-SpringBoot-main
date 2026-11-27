package org.example.loan.controller;

import org.example.loan.dto.PaymentRequestDTO;
import org.example.loan.model.Payment;
import org.example.loan.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Payment> addPayment(@Valid @RequestBody PaymentRequestDTO paymentRequest) {
        Payment payment = paymentService.addPayment(paymentRequest);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }
}
