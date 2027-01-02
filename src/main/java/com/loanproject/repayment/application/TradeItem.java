package com.loanproject.repayment.application;

import com.loanproject.repayment.domain.Trade;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 거래원장 한 줄. */
public record TradeItem(
        Long id,
        Integer sequence,
        String type,
        LocalDate tradeDate,
        Long amount,
        String accountNo,
        Long costAmount,
        Long chargedAmount,
        LocalDate valueDate,
        Integer repaySequence,
        LocalDate interestFrom,
        LocalDate interestTo,
        Long overdueInterest,
        Long normalInterest,
        Long principal,
        Long balanceAfter,
        Long unpaidInterestAfter,
        Long unpaidOverdueInterestAfter,
        Long unpaidCostAfter,
        String status,
        Long originTradeId,
        LocalDateTime createdAt,
        Long createdBy
) {

    public static TradeItem from(Trade trade) {
        return new TradeItem(
                trade.getId(),
                trade.getSequence(),
                trade.getType(),
                trade.getTradeDate(),
                trade.getAmount(),
                trade.getAccountNo(),
                trade.getCostAmount(),
                trade.getChargedAmount(),
                trade.getValueDate(),
                trade.getRepaySequence(),
                trade.getInterestFrom(),
                trade.getInterestTo(),
                trade.getOverdueInterest(),
                trade.getNormalInterest(),
                trade.getPrincipal(),
                trade.getBalanceAfter(),
                trade.getUnpaidInterestAfter(),
                trade.getUnpaidOverdueInterestAfter(),
                trade.getUnpaidCostAfter(),
                trade.getStatus(),
                trade.getOriginTradeId(),
                trade.getCreatedAt(),
                trade.getCreatedBy());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "TradeItem[id=" + id + "]";
    }
}
