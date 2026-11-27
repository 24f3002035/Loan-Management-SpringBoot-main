package org.example.loan.service;

import org.example.loan.dto.PaymentRequestDTO;
import org.example.loan.model.Payment;

public interface PaymentService {
    Payment addPayment(PaymentRequestDTO paymentRequest);
}