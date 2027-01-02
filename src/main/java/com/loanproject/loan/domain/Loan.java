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

/** 계약(채권). 지금은 조회만 한다. */
@Entity
@Table(name = "loan_info")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "cust_info_no", nullable = false)
    private Long customerId;

    @Column(name = "loan_amount")
    private Long loanAmount;

    @Column(name = "balance")
    private Long balance;

    @Column(name = "rate", precision = 5, scale = 3)
    private BigDecimal rate;

    @Column(name = "loan_term")
    private Integer loanTerm;

    @Column(name = "repay_method", length = 20)
    private String repayMethod;

    @Column(name = "repay_day", length = 2)
    private String repayDay;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "status", length = 2)
    private String status;

    @Column(name = "loan_app_no")
    private Long applicationId;

    @Column(name = "overdue_rate", precision = 5, scale = 3)
    private BigDecimal overdueRate;

    @Column(name = "contract_date")
    private LocalDate contractDate;

    @Column(name = "bank_code", length = 10)
    private String bankCode;

    @Column(name = "account_no", length = 255)
    private String accountNo;

    @Column(name = "save_time", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "update_time")
    private LocalDateTime updatedAt;

    @Column(name = "save_id")
    private Long createdBy;

    @Column(name = "update_id")
    private Long updatedBy;

    @Column(name = "del_time")
    private LocalDateTime deletedAt;

    protected Loan() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getLoanAmount() {
        return loanAmount;
    }

    public Long getBalance() {
        return balance;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public Integer getLoanTerm() {
        return loanTerm;
    }

    public String getRepayMethod() {
        return repayMethod;
    }

    public String getRepayDay() {
        return repayDay;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getStatus() {
        return status;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public BigDecimal getOverdueRate() {
        return overdueRate;
    }

    public LocalDate getContractDate() {
        return contractDate;
    }

    public String getBankCode() {
        return bankCode;
    }

    public String getAccountNo() {
        return accountNo;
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
