package com.loanproject.customer.application;

import com.loanproject.customer.domain.Customer;

/** 다른 도메인에 넘겨주는 고객 요약 정보. */
public record CustomerSummary(Long customerId, String name, String phone) {

    static CustomerSummary from(Customer customer) {
        return new CustomerSummary(customer.getId(), customer.getName(), customer.getPhone());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "CustomerSummary[customerId=" + customerId + "]";
    }
}
