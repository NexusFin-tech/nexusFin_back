package com.loanproject.loan.api.dto;

import com.loanproject.loan.domain.Loan;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 계약 내용 전체. */
public record LoanContract(
        Long loanId,
        Long applicationId,
        Long loanAmount,
        Long balance,
        BigDecimal rate,
        BigDecimal overdueRate,
        Integer loanTerm,
        String repayMethod,
        String repayDay,
        LocalDate contractDate,
        LocalDate startDate,
        LocalDate endDate,
        String bankCode,
        String accountNo,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) {

    public static LoanContract from(Loan loan) {
        return new LoanContract(loan.getId(), loan.getApplicationId(), loan.getLoanAmount(), loan.getBalance(),
                loan.getRate(), loan.getOverdueRate(), loan.getLoanTerm(), loan.getRepayMethod(), loan.getRepayDay(),
                loan.getContractDate(), loan.getStartDate(), loan.getEndDate(), loan.getBankCode(), loan.getAccountNo(),
                loan.getStatus(), loan.getCreatedAt(), loan.getUpdatedAt(), loan.getCreatedBy(), loan.getUpdatedBy());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "LoanContract[loanId=" + loanId + "]";
    }
}
