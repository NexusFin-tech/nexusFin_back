package com.loanproject.menu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record MenuOrderRequest(
        @Schema(description = "순서를 바꿀 소메뉴들의 상위메뉴 번호. 대메뉴 순서를 바꿀 때는 비운다")
        Long parentId,

        @NotEmpty(message = "메뉴 번호는 필수입니다.")
        @Schema(description = "같은 상위메뉴에 속한 모든 메뉴 번호를 원하는 순서대로")
        List<@NotNull Long> menuIds
) {
}
