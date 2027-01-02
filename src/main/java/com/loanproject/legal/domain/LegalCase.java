package com.loanproject.legal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 법착(법적 절차) 한 건. 지금은 조회만 한다. */
@Entity
@Table(name = "loan_info_law")
public class LegalCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "loan_info_no")
    private Long loanId;

    @Column(name = "law_div", length = 1)
    private String division;

    @Column(name = "law_type", length = 1)
    private String type;

    @Column(name = "law_type2", length = 1)
    private String subType;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "event_year", length = 10)
    private String caseYear;

    @Column(name = "event_code", length = 10)
    private String caseCode;

    @Column(name = "event_no", length = 10)
    private String caseNo;

    @Column(name = "court_code", length = 50)
    private String court;

    @Column(name = "party_name", length = 50)
    private String partyName;

    @Column(name = "party_role_cd", length = 1)
    private String partyRoleCode;

    @Column(name = "claim_principal_amt")
    private Long claimedPrincipal;

    @Column(name = "claim_amt")
    private Long claimedAmount;

    @Column(name = "lawsuit_req_dt")
    private LocalDate suedDate;

    @Column(name = "withdraw_release_yn", length = 1)
    private String withdrawnYn;

    @Column(name = "objection_dt")
    private LocalDate objectionDate;

    @Column(name = "exec_code", length = 50)
    private String executionTitle;

    @Column(name = "final_result_cd", length = 20)
    private String resultCode;

    @Column(name = "req_dt")
    private LocalDate requestedDate;

    @Column(name = "final_result_dt")
    private LocalDate resultDate;

    @Column(name = "confirmed_dt")
    private LocalDate confirmedDate;

    @Column(name = "ext_prescription_dt")
    private LocalDate prescriptionDate;

    @Column(name = "third_party_debtor", length = 50)
    private String thirdPartyDebtor;

    @Column(name = "save_time")
    private LocalDateTime createdAt;

    @Column(name = "update_time")
    private LocalDateTime updatedAt;

    @Column(name = "save_id")
    private Long createdBy;

    @Column(name = "update_id")
    private Long updatedBy;

    @Column(name = "del_time")
    private LocalDateTime deletedAt;

    protected LegalCase() {
    }

    public Long getId() {
        return id;
    }

    public Long getLoanId() {
        return loanId;
    }

    public String getDivision() {
        return division;
    }

    public String getType() {
        return type;
    }

    public String getSubType() {
        return subType;
    }

    public String getName() {
        return name;
    }

    public String getCaseYear() {
        return caseYear;
    }

    public String getCaseCode() {
        return caseCode;
    }

    public String getCaseNo() {
        return caseNo;
    }

    public String getCourt() {
        return court;
    }

    public String getPartyName() {
        return partyName;
    }

    public String getPartyRoleCode() {
        return partyRoleCode;
    }

    public Long getClaimedPrincipal() {
        return claimedPrincipal;
    }

    public Long getClaimedAmount() {
        return claimedAmount;
    }

    public LocalDate getSuedDate() {
        return suedDate;
    }

    public String getWithdrawnYn() {
        return withdrawnYn;
    }

    public LocalDate getObjectionDate() {
        return objectionDate;
    }

    public String getExecutionTitle() {
        return executionTitle;
    }

    public String getResultCode() {
        return resultCode;
    }

    public LocalDate getRequestedDate() {
        return requestedDate;
    }

    public LocalDate getResultDate() {
        return resultDate;
    }

    public LocalDate getConfirmedDate() {
        return confirmedDate;
    }

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public String getThirdPartyDebtor() {
        return thirdPartyDebtor;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }
}
