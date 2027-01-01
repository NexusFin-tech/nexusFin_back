package com.loanproject.member.api.dto;

/** 임시 비밀번호는 저장하지 않으므로 이 응답에서 한 번만 확인할 수 있다. */
public record PasswordResetResponse(String temporaryPassword) {

    @Override
    public String toString() {
        return "PasswordResetResponse[temporaryPassword=****]";
    }
}
