package com.loanproject.loan.application;

import com.loanproject.customer.application.CustomerService;
import com.loanproject.customer.application.CustomerSummary;
import com.loanproject.loan.api.dto.LoanListItem;
import com.loanproject.loan.domain.Loan;
import com.loanproject.loan.domain.LoanRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository loanRepository;
    private final CustomerService customerService;

    public LoanService(LoanRepository loanRepository, CustomerService customerService) {
        this.loanRepository = loanRepository;
        this.customerService = customerService;
    }

    // TODO: 계약이 많아지면 페이지 단위로 조회하고 검색도 서버에서 처리한다.
    public List<LoanListItem> getLoans() {
        List<Loan> loans = loanRepository.findByDeletedAtIsNullOrderByIdDesc();
        // 외래키가 있어 고객은 항상 존재한다.
        Map<Long, CustomerSummary> customers = customerService.getSummaries(
                loans.stream().map(Loan::getCustomerId).collect(Collectors.toSet()));
        return loans.stream().map(loan -> LoanListItem.of(loan, customers.get(loan.getCustomerId()))).toList();
    }
}
