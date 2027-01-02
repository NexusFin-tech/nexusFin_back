package com.loanproject.customer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 고객. 지금은 조회에 필요한 항목만 매핑한다. */
@Entity
@Table(name = "cust_info")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "addr1", length = 200)
    private String address;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "status", length = 2)
    private String status;

    @Column(name = "save_time", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "zipcode", length = 10)
    private String zipCode;

    @Column(name = "addr2", length = 200)
    private String addressDetail;

    @Column(name = "update_time")
    private LocalDateTime updatedAt;

    @Column(name = "save_id")
    private Long createdBy;

    @Column(name = "update_id")
    private Long updatedBy;

    @Column(name = "del_time")
    private LocalDateTime deletedAt;

    protected Customer() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getZipCode() {
        return zipCode;
    }

    public String getAddressDetail() {
        return addressDetail;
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
