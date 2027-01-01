package com.loanproject.organization.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganizationRequest(
        @Schema(description = "상위조직 번호. 최상위는 비운다")
        Long parentId,

        @NotBlank(message = "조직명은 필수입니다.")
        @Size(max = 50, message = "조직명은 50자 이하여야 합니다.")
        String name
) {
}
