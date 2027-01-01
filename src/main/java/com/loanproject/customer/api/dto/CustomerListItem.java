package com.loanproject.customer.api.dto;

import com.loanproject.customer.domain.Customer;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 고객 목록용. 주민번호, 상세주소처럼 목록과 검색에 필요 없는 개인정보는 담지 않는다. */
public record CustomerListItem(
        Long customerId,
        String name,
        String phone,
        LocalDate birthDate,
        String email,
        String address,
        String status,
        LocalDateTime createdAt
) {

    public static CustomerListItem from(Customer customer) {
        return new CustomerListItem(customer.getId(), customer.getName(), customer.getPhone(),
                customer.getBirthDate(), customer.getEmail(), customer.getAddress(), customer.getStatus(), customer.getCreatedAt());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "CustomerListItem[customerId=" + customerId + "]";
    }
}
