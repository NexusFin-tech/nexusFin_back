package com.loanproject.member.domain;

import com.loanproject.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class Member extends BaseTimeEntity {

    /** 회원상태 코드: 정상. 다른 코드가 확정되면 enum 으로 전환한다. */
    public static final String STATUS_NORMAL = "01";

    /** 처음 만든 관리자 계정. 메뉴 권한을 잘못 설정해도 되돌릴 수 있도록 항상 모든 메뉴를 쓸 수 있다. */
    private static final String ADMIN_LOGIN_ID = "admin";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "login_id", nullable = false, unique = true, length = 50)
    private String loginId;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "zipcode", length = 10)
    private String zipCode;

    @Column(name = "addr1", length = 200)
    private String address;

    @Column(name = "addr2", length = 200)
    private String addressDetail;

    @Column(name = "status", nullable = false, length = 2)
    private String status;

    protected Member() {
    }

    public Member(String loginId, String passwordHash, String name, String phone, LocalDate birthDate,
                  String email, String zipCode, String address, String addressDetail) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.email = email;
        this.zipCode = zipCode;
        this.address = address;
        this.addressDetail = addressDetail;
        this.status = STATUS_NORMAL;
    }

    public void updateInfo(String name, String phone, LocalDate birthDate, String email,
                           String zipCode, String address, String addressDetail) {
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.email = email;
        this.zipCode = zipCode;
        this.address = address;
        this.addressDetail = addressDetail;
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isAdmin() {
        return ADMIN_LOGIN_ID.equals(loginId);
    }

    public boolean isNormal() {
        return STATUS_NORMAL.equals(status);
    }

    public Long getId() {
        return id;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getPasswordHash() {
        return passwordHash;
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

    public String getEmail() {
        return email;
    }

    public String getZipCode() {
        return zipCode;
    }

    public String getAddress() {
        return address;
    }

    public String getAddressDetail() {
        return addressDetail;
    }

    public String getStatus() {
        return status;
    }
}
