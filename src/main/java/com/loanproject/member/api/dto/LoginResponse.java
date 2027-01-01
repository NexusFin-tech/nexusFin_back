package com.loanproject.member.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(description = "만료까지 남은 시간(초)", example = "10800") long expiresIn
) {

    @Override
    public String toString() {
        return "LoginResponse[accessToken=****, tokenType=" + tokenType + ", expiresIn=" + expiresIn + "]";
    }
}
