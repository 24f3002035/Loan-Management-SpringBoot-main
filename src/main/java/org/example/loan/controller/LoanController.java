package org.example.loan.controller;

import org.example.loan.dto.LoanRequestDTO;
import org.example.loan.dto.LoanSummaryDTO;
import org.example.loan.model.Loan;
import org.example.loan.model.LoanStatus;
import org.example.loan.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<Loan> createLoan(@Valid @RequestBody LoanRequestDTO loanRequest) {
        Loan createdLoan = loanService.createLoan(loanRequest);
        return new ResponseEntity<>(createdLoan, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<Loan>> getAllLoans(
            @RequestParam(required = false) LoanStatus status,
            @PageableDefault(size = 10, sort = "createdDate") Pageable pageable) {

        Page<Loan> loans = loanService.getAllLoans(status, pageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<LoanSummaryDTO> getLoanSummary(@PathVariable Long id) {
        LoanSummaryDTO summary = loanService.getLoanSummary(id);
        return ResponseEntity.ok(summary);
    }


}
