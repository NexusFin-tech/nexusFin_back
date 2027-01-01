package com.loanproject.menu.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

/** 전체 교체 방식이다. */
public record MenuPermissionRequest(
        @NotNull(message = "공개 범위는 필수입니다.")
        Boolean restricted,

        @NotNull(message = "조직 번호는 필수입니다.")
        Set<@NotNull Long> orgIds,

        @NotNull(message = "직원 번호는 필수입니다.")
        Set<@NotNull Long> memberIds
) {
}
