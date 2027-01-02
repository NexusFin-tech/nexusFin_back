package com.loanproject.customer.application;

import com.loanproject.customer.api.dto.CustomerListItem;
import com.loanproject.customer.domain.CustomerRepository;
import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // TODO: 고객이 많아지면 페이지 단위로 조회하고 검색도 서버에서 처리한다.
    public List<CustomerListItem> getCustomers() {
        return customerRepository.findByDeletedAtIsNullOrderByIdDesc().stream().map(CustomerListItem::from).toList();
    }

    public CustomerDetail getCustomer(Long customerId) {
        return customerRepository.findById(customerId).map(CustomerDetail::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

    /** 고객번호로 묶어서 돌려준다. 목록에서 고객을 한 명씩 조회하지 않도록 한 번에 읽는다. */
    public Map<Long, CustomerSummary> getSummaries(Collection<Long> customerIds) {
        return customerRepository.findAllById(customerIds).stream()
                .map(CustomerSummary::from)
                .collect(Collectors.toMap(CustomerSummary::customerId, Function.identity()));
    }
}
