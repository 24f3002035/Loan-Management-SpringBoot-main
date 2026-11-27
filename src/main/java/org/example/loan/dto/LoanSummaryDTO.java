package org.example.loan.dto;

import org.example.loan.model.Loan;
import org.example.loan.model.Payment;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder // We use the Builder pattern for easy construction
public class LoanSummaryDTO {
    private Loan loanDetails;
    private List<Payment> paymentHistory;
    private BigDecimal totalAmountPaid;
    private BigDecimal totalRepayableAmount;
    private BigDecimal remainingBalance;
}
