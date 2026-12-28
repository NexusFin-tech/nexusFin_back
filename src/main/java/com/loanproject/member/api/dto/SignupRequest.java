package com.loanproject.member.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record SignupRequest(
        @Schema(example = "hong1234")
        @NotNull(message = "아이디는 필수입니다.")
        @Pattern(regexp = "^[a-z][a-z0-9_]{3,19}$",
                message = "아이디는 영문 소문자로 시작하는 4~20자의 영문 소문자, 숫자, 밑줄(_)이어야 합니다.")
        String loginId,

        // BCrypt 는 72바이트까지만 처리하므로 ASCII 64자로 제한한다.
        @Schema(example = "password123")
        @NotNull(message = "비밀번호는 필수입니다.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])[\\x21-\\x7E]{8,64}$",
                message = "비밀번호는 영문과 숫자를 포함한 8~64자여야 하며 공백과 한글은 사용할 수 없습니다.")
        String password,

        @Schema(example = "홍길동")
        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
        String name,

        @Schema(example = "010-1234-5678")
        @NotNull(message = "휴대폰 번호는 필수입니다.")
        @Pattern(regexp = "^01[016789]-?[0-9]{3,4}-?[0-9]{4}$", message = "휴대폰 번호 형식이 올바르지 않습니다.")
        String phone,

        @Schema(example = "1995-03-15")
        @Past(message = "생년월일은 과거 날짜여야 합니다.")
        LocalDate birthDate,

        @Schema(example = "hong@example.com")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
        String email,

        @Schema(example = "06236")
        @Size(max = 10, message = "우편번호는 10자 이하여야 합니다.")
        String zipCode,

        @Schema(example = "서울특별시 강남구 테헤란로 1")
        @Size(max = 200, message = "주소는 200자 이하여야 합니다.")
        String address,

        @Schema(example = "101호")
        @Size(max = 200, message = "상세주소는 200자 이하여야 합니다.")
        String addressDetail
) {

    /** 로그에 비밀번호와 개인정보가 찍히지 않도록 아이디만 노출한다. */
    @Override
    public String toString() {
        return "SignupRequest[loginId=" + loginId + "]";
    }
}
