package com.loanproject.repayment.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findByLoanIdAndDeletedAtIsNullOrderBySequenceDescIdDesc(Long loanId);
}
