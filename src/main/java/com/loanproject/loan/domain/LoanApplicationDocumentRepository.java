package com.loanproject.loan.domain;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationDocumentRepository extends JpaRepository<LoanApplicationDocument, Long> {

    List<LoanApplicationDocument> findByApplicationIdInAndDeletedAtIsNullOrderById(Collection<Long> applicationIds);
}
