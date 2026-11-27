package org.example.loan.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal principalAmount;


    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(nullable = false)
    private Integer tenureMonth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status;

    @Column(nullable = false)
    private LocalDate createdDate;


    // Total amount to be repaid (Principal + Simple Interest)
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalRepayableAmount;

    // The fixed monthly EMI amount
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal monthlyEmiAmount;

}
