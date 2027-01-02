package com.loanproject.loan.api.dto;

import com.loanproject.customer.application.CustomerDetail;
import com.loanproject.legal.application.LegalCaseItem;
import com.loanproject.repayment.application.TradeItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

public record LoanDetailResponse(
        LoanContract contract,
        CustomerDetail customer,
        @Schema(description = "이 고객의 모든 대출신청. loanId 가 이 계약이면 이 계약의 신청이다") List<LoanApplicationDetail> applications,
        @Schema(description = "거래원장. 최근 거래가 먼저 온다") List<TradeItem> trades,
        List<LegalCaseItem> legalCases,
        @Schema(description = "이 고객의 다른 채권") List<LoanListItem> otherLoans,
        @Schema(description = "응답에 나오는 직원번호의 이름") Map<Long, String> staffNames
) {
}
