package com.loanproject.organization.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

/** 전체 교체 방식이다. 목록에 없는 직원은 조직에서 빠진다. */
public record OrganizationMembersRequest(
        @NotNull(message = "직원 번호는 필수입니다.")
        Set<@NotNull Long> memberIds
) {
}
