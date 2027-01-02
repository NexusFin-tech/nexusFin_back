package com.loanproject.loan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 대출신청 서류. 지금은 조회만 한다. */
@Entity
@Table(name = "loan_info_app_doc")
public class LoanApplicationDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_info_app_doc_no")
    private Long id;

    @Column(name = "loan_info_app_no")
    private Long applicationId;

    @Column(name = "doc_type_cd", length = 2)
    private String typeCode;

    @Column(name = "doc_nm", length = 100)
    private String name;

    @Column(name = "submit_dt")
    private LocalDate submittedDate;

    @Column(name = "chk_stat_cd", length = 2)
    private String status;

    @Column(name = "save_time")
    private LocalDateTime createdAt;

    @Column(name = "del_time")
    private LocalDateTime deletedAt;

    protected LoanApplicationDocument() {
    }

    public Long getId() {
        return id;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public String getName() {
        return name;
    }

    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
