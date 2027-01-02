package com.loanproject.legal.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegalCaseRepository extends JpaRepository<LegalCase, Long> {

    List<LegalCase> findByLoanIdAndDeletedAtIsNullOrderByIdDesc(Long loanId);
}
