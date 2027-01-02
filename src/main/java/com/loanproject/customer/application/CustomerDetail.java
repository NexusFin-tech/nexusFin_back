package com.loanproject.customer.application;

import com.loanproject.customer.domain.Customer;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 고객 상세 정보. 주민번호는 내려 주지 않는다. */
public record CustomerDetail(
        Long customerId,
        String name,
        String phone,
        LocalDate birthDate,
        String email,
        String zipCode,
        String address,
        String addressDetail,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) {

    static CustomerDetail from(Customer customer) {
        return new CustomerDetail(customer.getId(), customer.getName(), customer.getPhone(), customer.getBirthDate(),
                customer.getEmail(), customer.getZipCode(), customer.getAddress(), customer.getAddressDetail(),
                customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt(), customer.getCreatedBy(),
                customer.getUpdatedBy());
    }

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "CustomerDetail[customerId=" + customerId + "]";
    }
}
