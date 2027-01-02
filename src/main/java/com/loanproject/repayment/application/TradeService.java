package com.loanproject.repayment.application;

import com.loanproject.repayment.domain.TradeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TradeService {

    private final TradeRepository tradeRepository;

    public TradeService(TradeRepository tradeRepository) {
        this.tradeRepository = tradeRepository;
    }

    /** 최근 거래가 먼저 온다. */
    public List<TradeItem> getTrades(Long loanId) {
        return tradeRepository.findByLoanIdAndDeletedAtIsNullOrderBySequenceDescIdDesc(loanId).stream()
                .map(TradeItem::from).toList();
    }
}
