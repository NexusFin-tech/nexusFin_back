package com.loanproject.member.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** 전체 교체 방식이다. 보내지 않은 선택 항목은 비워진다. */
public record UpdateMemberRequest(
        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
        String name,

        @NotNull(message = "휴대폰 번호는 필수입니다.")
        @Pattern(regexp = "^01[016789]-?[0-9]{3,4}-?[0-9]{4}$", message = "휴대폰 번호 형식이 올바르지 않습니다.")
        String phone,

        @Past(message = "생년월일은 과거 날짜여야 합니다.")
        LocalDate birthDate,

        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
        String email,

        @Size(max = 10, message = "우편번호는 10자 이하여야 합니다.")
        String zipCode,

        @Size(max = 200, message = "주소는 200자 이하여야 합니다.")
        String address,

        @Size(max = 200, message = "상세주소는 200자 이하여야 합니다.")
        String addressDetail
) {

    /** 로그에 개인정보가 찍히지 않게 한다. */
    @Override
    public String toString() {
        return "UpdateMemberRequest[****]";
    }
}
