package org.example.loan.service;

import org.example.loan.dto.LoanRequestDTO;
import org.example.loan.dto.LoanSummaryDTO;
import org.example.loan.model.Loan;
import org.example.loan.model.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LoanService {
    Loan createLoan(LoanRequestDTO loanRequest);

    Page<Loan> getAllLoans(LoanStatus status, Pageable pageable);

    LoanSummaryDTO getLoanSummary(Long loanId);

    Loan findLoanById(Long loanId);

    void checkForLoanDefaults();
}
