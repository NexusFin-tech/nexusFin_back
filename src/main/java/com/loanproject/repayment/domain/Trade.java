package com.loanproject.repayment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 거래원장의 거래 한 건. 지금은 조회만 한다. */
@Entity
@Table(name = "loan_info_trade")
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "loan_info_no")
    private Long loanId;

    @Column(name = "trade_seq")
    private Integer sequence;

    @Column(name = "trade_type", length = 2)
    private String type;

    @Column(name = "trade_date")
    private LocalDate tradeDate;

    @Column(name = "trade_money")
    private Long amount;

    @Column(name = "account_number", length = 20)
    private String accountNo;

    @Column(name = "cost_money")
    private Long costAmount;

    @Column(name = "charge_money")
    private Long chargedAmount;

    @Column(name = "value_date")
    private LocalDate valueDate;

    @Column(name = "repay_seq")
    private Integer repaySequence;

    @Column(name = "int_start_date")
    private LocalDate interestFrom;

    @Column(name = "int_end_date")
    private LocalDate interestTo;

    @Column(name = "overdue_int_money")
    private Long overdueInterest;

    @Column(name = "normal_int_money")
    private Long normalInterest;

    @Column(name = "principal_money")
    private Long principal;

    @Column(name = "after_balance")
    private Long balanceAfter;

    @Column(name = "after_unpaid_int")
    private Long unpaidInterestAfter;

    @Column(name = "after_unpaid_overdue_int")
    private Long unpaidOverdueInterestAfter;

    @Column(name = "after_unpaid_cost")
    private Long unpaidCostAfter;

    @Column(name = "trade_status", length = 2)
    private String status;

    @Column(name = "origin_trade_no")
    private Long originTradeId;

    @Column(name = "save_time")
    private LocalDateTime createdAt;

    @Column(name = "save_id")
    private Long createdBy;

    @Column(name = "del_time")
    private LocalDateTime deletedAt;

    protected Trade() {
    }

    public Long getId() {
        return id;
    }

    public Long getLoanId() {
        return loanId;
    }

    public Integer getSequence() {
        return sequence;
    }

    public String getType() {
        return type;
    }

    public LocalDate getTradeDate() {
        return tradeDate;
    }

    public Long getAmount() {
        return amount;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public Long getCostAmount() {
        return costAmount;
    }

    public Long getChargedAmount() {
        return chargedAmount;
    }

    public LocalDate getValueDate() {
        return valueDate;
    }

    public Integer getRepaySequence() {
        return repaySequence;
    }

    public LocalDate getInterestFrom() {
        return interestFrom;
    }

    public LocalDate getInterestTo() {
        return interestTo;
    }

    public Long getOverdueInterest() {
        return overdueInterest;
    }

    public Long getNormalInterest() {
        return normalInterest;
    }

    public Long getPrincipal() {
        return principal;
    }

    public Long getBalanceAfter() {
        return balanceAfter;
    }

    public Long getUnpaidInterestAfter() {
        return unpaidInterestAfter;
    }

    public Long getUnpaidOverdueInterestAfter() {
        return unpaidOverdueInterestAfter;
    }

    public Long getUnpaidCostAfter() {
        return unpaidCostAfter;
    }

    public String getStatus() {
        return status;
    }

    public Long getOriginTradeId() {
        return originTradeId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }
}
