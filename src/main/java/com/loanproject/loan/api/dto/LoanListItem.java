package com.loanproject.loan.api.dto;

import com.loanproject.customer.application.CustomerSummary;
import com.loanproject.loan.domain.Loan;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 채권 목록용. 계좌번호처럼 목록에 필요 없는 정보는 담지 않는다. */
public record LoanListItem(
        @Schema(description = "계약번호") Long loanId,
        Long customerId,
        String customerName,
        String customerPhone,
        @Schema(description = "원금") Long loanAmount,
        @Schema(description = "잔액") Long balance,
        @Schema(description = "금리(%)", example = "5.250") BigDecimal rate,
        @Schema(description = "대출기간(개월)") Integer loanTerm,
        String repayMethod,
        String repayDay,
        @Schema(description = "대출실행일") LocalDate startDate,
        @Schema(description = "만기일") LocalDate endDate,
        @Schema(description = "계약상태 코드", example = "01") String status
) {

    public static LoanListItem of(Loan loan, CustomerSummary customer) {
        return new LoanListItem(loan.getId(), loan.getCustomerId(), customer.name(), customer.phone(),
                loan.getLoanAmount(), loan.getBalance(), loan.getRate(), loan.getLoanTerm(), loan.getRepayMethod(),
                loan.getRepayDay(), loan.getStartDate(), loan.getEndDate(), loan.getStatus());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "LoanListItem[loanId=" + loanId + "]";
    }
}
