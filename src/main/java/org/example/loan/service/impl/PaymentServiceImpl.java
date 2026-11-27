package org.example.loan.service.impl;

import org.example.loan.dto.PaymentRequestDTO;
import org.example.loan.exception.InvalidLoanStatusException;
import org.example.loan.exception.InvalidPaymentException;
import org.example.loan.model.Loan;
import org.example.loan.model.LoanStatus;
import org.example.loan.model.Payment;
import org.example.loan.repository.LoanRepository;
import org.example.loan.repository.PaymentRepository;
import org.example.loan.service.LoanService;
import org.example.loan.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;
    private final LoanService loanService; // To find the loan

    @Override
    @Transactional
    public Payment addPayment(PaymentRequestDTO dto) {
        Loan loan = loanService.findLoanById(dto.getLoanId());

        if (loan.getStatus() == LoanStatus.CLOSED) {
            throw new InvalidLoanStatusException("Cannot make payment to a CLOSED loan.");
        }

        if (loan.getStatus() == LoanStatus.DEFAULTED) {
            throw new InvalidLoanStatusException("Cannot make payment to a DEFAULTED loan. Please contact support.");
        }

        BigDecimal currentTotalPaid = paymentRepository.findTotalAmountPaidByLoanId(loan.getId())
                .orElse(BigDecimal.ZERO);

        BigDecimal remainingBalance = loan.getTotalRepayableAmount().subtract(currentTotalPaid);

        // Compare the new payment amount to the remaining balance
        if (dto.getAmountPaid().compareTo(remainingBalance) > 0) {
            // If the payment is greater, throw our new exception
            throw new InvalidPaymentException(
                    "Payment amount of " + dto.getAmountPaid() +
                            " exceeds the remaining balance of " + remainingBalance
            );
        }

        // --- Payment is valid, proceed to save --- \\
        Payment payment = new Payment();
        payment.setLoan(loan);
        payment.setAmountPaid(dto.getAmountPaid());
        payment.setPaymentDate(LocalDate.now());
        Payment savedPayment = paymentRepository.save(payment);

        BigDecimal newTotalPaid = currentTotalPaid.add(savedPayment.getAmountPaid());

        if (newTotalPaid.compareTo(loan.getTotalRepayableAmount()) == 0) {
            loan.setStatus(LoanStatus.CLOSED);
            loanRepository.save(loan);
        }

        return savedPayment;
    }
}
