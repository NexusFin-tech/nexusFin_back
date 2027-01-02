package com.loanproject.loan.api.dto;

import com.loanproject.loan.domain.LoanApplicationDocument;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 대출신청 서류. 서버 안의 파일 위치는 내려 주지 않는다. */
public record LoanDocumentItem(
        Long id,
        String typeCode,
        String name,
        LocalDate submittedDate,
        String status,
        LocalDateTime createdAt
) {

    public static LoanDocumentItem from(LoanApplicationDocument loanApplicationDocument) {
        return new LoanDocumentItem(
                loanApplicationDocument.getId(),
                loanApplicationDocument.getTypeCode(),
                loanApplicationDocument.getName(),
                loanApplicationDocument.getSubmittedDate(),
                loanApplicationDocument.getStatus(),
                loanApplicationDocument.getCreatedAt());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "LoanDocumentItem[id=" + id + "]";
    }
}
