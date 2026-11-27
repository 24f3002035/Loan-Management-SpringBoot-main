package org.example.loan.repository;


import org.example.loan.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT SUM(p.amountPaid) FROM Payment p WHERE p.loan.id = :loanId")
    Optional<BigDecimal> findTotalAmountPaidByLoanId(@Param("loanId") Long loanId);

    List<Payment> findByLoanId(Long loanId);
}
