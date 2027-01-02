package com.loanproject.loan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 대출신청. 지금은 조회만 한다. */
@Entity
@Table(name = "loan_info_app")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_info_app_no")
    private Long id;

    @Column(name = "cust_info_no")
    private Long customerId;

    @Column(name = "loan_info_no")
    private Long loanId;

    @Column(name = "prod_cd", length = 10)
    private String productCode;

    @Column(name = "app_chnl_cd", length = 2)
    private String channelCode;

    @Column(name = "app_dt")
    private LocalDate appliedDate;

    @Column(name = "app_amt")
    private Long appliedAmount;

    @Column(name = "app_term_mm")
    private Integer appliedTerm;

    @Column(name = "hope_repay_mthd_cd", length = 20)
    private String hopeRepayMethod;

    @Column(name = "hope_repay_day", length = 2)
    private String hopeRepayDay;

    @Column(name = "grace_term_mm")
    private Integer graceTerm;

    @Column(name = "loan_purp_cd", length = 2)
    private String purposeCode;

    @Column(name = "loan_purp_dtl", length = 200)
    private String purposeDetail;

    @Column(name = "dpst_bank_cd", length = 10)
    private String bankCode;

    @Column(name = "dpst_acct_no", length = 255)
    private String accountNo;

    @Column(name = "ocpt_cd", length = 2)
    private String occupationCode;

    @Column(name = "cmpy_nm", length = 100)
    private String companyName;

    @Column(name = "cmpy_addr", length = 200)
    private String companyAddress;

    @Column(name = "join_cmpy_dt")
    private LocalDate joinedDate;

    @Column(name = "annl_incm_amt")
    private Long annualIncome;

    @Column(name = "incm_prf_cd", length = 2)
    private String incomeProofCode;

    @Column(name = "house_type_cd", length = 2)
    private String houseTypeCode;

    @Column(name = "exist_loan_cnt")
    private Integer existingLoanCount;

    @Column(name = "exist_loan_bal")
    private Long existingLoanBalance;

    @Column(name = "annl_exist_repay_amt")
    private Long annualExistingRepayment;

    @Column(name = "cr_score")
    private Integer creditScore;

    @Column(name = "cr_grade_cd", length = 2)
    private String creditGradeCode;

    @Column(name = "cr_inq_dt")
    private LocalDate creditInquiredDate;

    @Column(name = "dsr", precision = 6, scale = 3)
    private BigDecimal dsr;

    @Column(name = "dti", precision = 6, scale = 3)
    private BigDecimal dti;

    @Column(name = "coll_yn", length = 1)
    private String collateralYn;

    @Column(name = "coll_type_cd", length = 2)
    private String collateralTypeCode;

    @Column(name = "coll_eval_amt")
    private Long collateralAmount;

    @Column(name = "ltv", precision = 6, scale = 3)
    private BigDecimal ltv;

    @Column(name = "app_stat_cd", length = 2)
    private String status;

    @Column(name = "scrn_dt")
    private LocalDate reviewedDate;

    @Column(name = "aprv_amt")
    private Long approvedAmount;

    @Column(name = "aprv_rate", precision = 5, scale = 3)
    private BigDecimal approvedRate;

    @Column(name = "aprv_term_mm")
    private Integer approvedTerm;

    @Column(name = "aprv_dt")
    private LocalDate approvedDate;

    @Column(name = "aprv_valid_end_dt")
    private LocalDate approvalValidUntil;

    @Column(name = "rjct_rsn_cd", length = 4)
    private String rejectCode;

    @Column(name = "rjct_rsn", length = 200)
    private String rejectReason;

    @Column(name = "cncl_dt")
    private LocalDate canceledDate;

    @Column(name = "cncl_rsn", length = 200)
    private String cancelReason;

    @Column(name = "indv_info_agr_yn", length = 1)
    private String privacyAgreedYn;

    @Column(name = "cr_inq_agr_yn", length = 1)
    private String creditInquiryAgreedYn;

    @Column(name = "doc_submit_yn", length = 1)
    private String documentSubmittedYn;

    @Column(name = "idnt_vrfy_mthd_cd", length = 2)
    private String identityMethodCode;

    @Column(name = "chrg_emp_info_no")
    private Long managerId;

    @Column(name = "scrn_emp_info_no")
    private Long reviewerId;

    @Column(name = "rmk", length = 500)
    private String remark;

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

    protected LoanApplication() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getLoanId() {
        return loanId;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public Long getAppliedAmount() {
        return appliedAmount;
    }

    public Integer getAppliedTerm() {
        return appliedTerm;
    }

    public String getHopeRepayMethod() {
        return hopeRepayMethod;
    }

    public String getHopeRepayDay() {
        return hopeRepayDay;
    }

    public Integer getGraceTerm() {
        return graceTerm;
    }

    public String getPurposeCode() {
        return purposeCode;
    }

    public String getPurposeDetail() {
        return purposeDetail;
    }

    public String getBankCode() {
        return bankCode;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public String getOccupationCode() {
        return occupationCode;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public Long getAnnualIncome() {
        return annualIncome;
    }

    public String getIncomeProofCode() {
        return incomeProofCode;
    }

    public String getHouseTypeCode() {
        return houseTypeCode;
    }

    public Integer getExistingLoanCount() {
        return existingLoanCount;
    }

    public Long getExistingLoanBalance() {
        return existingLoanBalance;
    }

    public Long getAnnualExistingRepayment() {
        return annualExistingRepayment;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public String getCreditGradeCode() {
        return creditGradeCode;
    }

    public LocalDate getCreditInquiredDate() {
        return creditInquiredDate;
    }

    public BigDecimal getDsr() {
        return dsr;
    }

    public BigDecimal getDti() {
        return dti;
    }

    public String getCollateralYn() {
        return collateralYn;
    }

    public String getCollateralTypeCode() {
        return collateralTypeCode;
    }

    public Long getCollateralAmount() {
        return collateralAmount;
    }

    public BigDecimal getLtv() {
        return ltv;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getReviewedDate() {
        return reviewedDate;
    }

    public Long getApprovedAmount() {
        return approvedAmount;
    }

    public BigDecimal getApprovedRate() {
        return approvedRate;
    }

    public Integer getApprovedTerm() {
        return approvedTerm;
    }

    public LocalDate getApprovedDate() {
        return approvedDate;
    }

    public LocalDate getApprovalValidUntil() {
        return approvalValidUntil;
    }

    public String getRejectCode() {
        return rejectCode;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public LocalDate getCanceledDate() {
        return canceledDate;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public String getPrivacyAgreedYn() {
        return privacyAgreedYn;
    }

    public String getCreditInquiryAgreedYn() {
        return creditInquiryAgreedYn;
    }

    public String getDocumentSubmittedYn() {
        return documentSubmittedYn;
    }

    public String getIdentityMethodCode() {
        return identityMethodCode;
    }

    public Long getManagerId() {
        return managerId;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public String getRemark() {
        return remark;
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
