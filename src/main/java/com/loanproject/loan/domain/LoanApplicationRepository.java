package com.loanproject.loan.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    List<LoanApplication> findByCustomerIdAndDeletedAtIsNullOrderByIdDesc(Long customerId);
}
