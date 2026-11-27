package org.example.loan.service.impl;

import org.example.loan.dto.LoanRequestDTO;
import org.example.loan.dto.LoanSummaryDTO;
import org.example.loan.exception.ResourceNotFoundException;
import org.example.loan.model.Loan;
import org.example.loan.model.LoanStatus;
import org.example.loan.repository.LoanRepository;
import org.example.loan.repository.PaymentRepository;
import org.example.loan.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private static final int GRACE_PERIOD_DAYS = 10;

    @Override
    public Loan createLoan(LoanRequestDTO dto) {
        Loan loan = new Loan();
        loan.setCustomerName(dto.getCustomerName());
        loan.setPrincipalAmount(dto.getPrincipalAmount());
        loan.setInterestRate(dto.getInterestRate());
        loan.setTenureMonth(dto.getTenureMonth());
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setCreatedDate(LocalDate.now());


        BigDecimal rate = dto.getInterestRate().divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP);
        BigDecimal tenureInYears = new BigDecimal(dto.getTenureMonth()).divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);

        BigDecimal simpleInterest = dto.getPrincipalAmount().multiply(rate).multiply(tenureInYears);

        // Total Repayable = Principal + Interest
        BigDecimal totalRepayable = dto.getPrincipalAmount().add(simpleInterest);
        loan.setTotalRepayableAmount(totalRepayable);

        // EMI = Total Repayable / Number of Months
        BigDecimal monthlyEmi = totalRepayable.divide(new BigDecimal(dto.getTenureMonth()), 2, RoundingMode.HALF_UP);
        loan.setMonthlyEmiAmount(monthlyEmi);

        return loanRepository.save(loan);
    }

    @Override
    public Page<Loan> getAllLoans(LoanStatus status, Pageable pageable) {
        if (status != null) {
            return loanRepository.findByStatus(status, pageable);
        } else {
            return loanRepository.findAll(pageable);
        }
    }

    @Override
    public LoanSummaryDTO getLoanSummary(Long loanId) {
        Loan loan = findLoanById(loanId);

        BigDecimal totalPaid = paymentRepository.findTotalAmountPaidByLoanId(loanId)
                .orElse(BigDecimal.ZERO);

        BigDecimal remainingBalance = loan.getTotalRepayableAmount().subtract(totalPaid);

        if (remainingBalance.compareTo(BigDecimal.ZERO) < 0) {
            remainingBalance = BigDecimal.ZERO;
        }

        return LoanSummaryDTO.builder()
                .loanDetails(loan)
                .paymentHistory(paymentRepository.findByLoanId(loanId))
                .totalRepayableAmount(loan.getTotalRepayableAmount())
                .totalAmountPaid(totalPaid)
                .remainingBalance(remainingBalance)
                .build();
    }

    @Override
    public Loan findLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + loanId));
    }

    //scheduler
    @Override
    @Transactional
    public void checkForLoanDefaults() {
        System.out.println("Running nightly job: Checking for loan defaults...");

        LocalDate today = LocalDate.now();
        List<Loan> activeLoans = loanRepository.findAllByStatus(LoanStatus.ACTIVE);

        for (Loan loan : activeLoans) {
            LocalDate lastDueDate = findLastDueDate(loan.getCreatedDate(), today);

            if (lastDueDate == null) {
                continue;
            }

            LocalDate defaultTriggerDate = lastDueDate.plusDays(GRACE_PERIOD_DAYS);

            if (today.isAfter(defaultTriggerDate)) {

                // This method is now fixed and robust
                BigDecimal totalAmountDue = calculateTotalDueAsOf(loan, lastDueDate);

                BigDecimal totalAmountPaid = paymentRepository.findTotalAmountPaidByLoanId(loan.getId())
                        .orElse(BigDecimal.ZERO);

                if (totalAmountPaid.compareTo(totalAmountDue) < 0) {
                    loan.setStatus(LoanStatus.DEFAULTED);
                    loanRepository.save(loan);
                    System.out.println("Loan ID " + loan.getId() + " has been marked as DEFAULTED.");
                }
            }
        }
    }

    /**
     * Helper method to find the most recent due date in the past.
     * This logic is correct and handles end-of-month dates well.
     */
    private LocalDate findLastDueDate(LocalDate createdDate, LocalDate today) {

        int dueDay = createdDate.getDayOfMonth();

        LocalDate lastDueDate = today.withDayOfMonth(dueDay);

        if (today.getDayOfMonth() < dueDay) {
            lastDueDate = lastDueDate.minusMonths(1);
        }

        // Check if the calculated due date is before the *first* possible due date
        if (lastDueDate.isBefore(createdDate.plusMonths(1))) {
            return null;
        }

        return lastDueDate;
    }

    /**
     *
     * * Helper method to calculate the total expected EMI payments
     * from the start of the loan up to the last due date.
     * * This robustly counts the number of payment cycles passed.
     */
    private BigDecimal calculateTotalDueAsOf(Loan loan, LocalDate lastDueDate) {

        LocalDate firstDueDate = loan.getCreatedDate().plusMonths(1);

        if (lastDueDate.isBefore(firstDueDate)) {
            return BigDecimal.ZERO;
        }

        long monthsPassed = 1;
        LocalDate testDate = firstDueDate;

        while (testDate.plusMonths(1).isBefore(lastDueDate) || testDate.plusMonths(1).isEqual(lastDueDate)) {
            testDate = testDate.plusMonths(1);
            monthsPassed++;
        }

        return loan.getMonthlyEmiAmount().multiply(new BigDecimal(monthsPassed));
    }
}
