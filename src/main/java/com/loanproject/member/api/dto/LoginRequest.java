package com.loanproject.member.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "hong1234")
        @NotBlank(message = "아이디는 필수입니다.")
        String loginId,

        @Schema(example = "password123")
        @NotBlank(message = "비밀번호는 필수입니다.")
        String password
) {

    @Override
    public String toString() {
        return "LoginRequest[loginId=" + loginId + ", password=****]";
    }
}
