package org.example.loan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequestDTO {

    @NotNull(message = "Loan ID is required")
    private Long loanId;

    @NotNull(message = "Amount paid is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be positive")
    private BigDecimal amountPaid;
}
