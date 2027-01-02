package com.loanproject.loan.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByDeletedAtIsNullOrderByIdDesc();

    List<Loan> findByCustomerIdAndDeletedAtIsNullOrderByIdDesc(Long customerId);

    Optional<Loan> findByIdAndDeletedAtIsNull(Long id);
}
