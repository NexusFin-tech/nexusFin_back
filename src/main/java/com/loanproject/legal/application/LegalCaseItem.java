package com.loanproject.legal.application;

import com.loanproject.legal.domain.LegalCase;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 법착 한 건. */
public record LegalCaseItem(
        Long id,
        String division,
        String type,
        String subType,
        String name,
        String caseYear,
        String caseCode,
        String caseNo,
        String court,
        String partyName,
        String partyRoleCode,
        Long claimedPrincipal,
        Long claimedAmount,
        LocalDate suedDate,
        String withdrawnYn,
        LocalDate objectionDate,
        String executionTitle,
        String resultCode,
        LocalDate requestedDate,
        LocalDate resultDate,
        LocalDate confirmedDate,
        LocalDate prescriptionDate,
        String thirdPartyDebtor,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) {

    public static LegalCaseItem from(LegalCase legalCase) {
        return new LegalCaseItem(
                legalCase.getId(),
                legalCase.getDivision(),
                legalCase.getType(),
                legalCase.getSubType(),
                legalCase.getName(),
                legalCase.getCaseYear(),
                legalCase.getCaseCode(),
                legalCase.getCaseNo(),
                legalCase.getCourt(),
                legalCase.getPartyName(),
                legalCase.getPartyRoleCode(),
                legalCase.getClaimedPrincipal(),
                legalCase.getClaimedAmount(),
                legalCase.getSuedDate(),
                legalCase.getWithdrawnYn(),
                legalCase.getObjectionDate(),
                legalCase.getExecutionTitle(),
                legalCase.getResultCode(),
                legalCase.getRequestedDate(),
                legalCase.getResultDate(),
                legalCase.getConfirmedDate(),
                legalCase.getPrescriptionDate(),
                legalCase.getThirdPartyDebtor(),
                legalCase.getCreatedAt(),
                legalCase.getUpdatedAt(),
                legalCase.getCreatedBy(),
                legalCase.getUpdatedBy());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "LegalCaseItem[id=" + id + "]";
    }
}
