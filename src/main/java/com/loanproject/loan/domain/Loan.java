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

/** 계약(채권). 지금은 목록 조회에 필요한 항목만 매핑한다. */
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
}
