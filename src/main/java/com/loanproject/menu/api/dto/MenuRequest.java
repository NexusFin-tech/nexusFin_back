package com.loanproject.menu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MenuRequest(
        @Schema(description = "상위메뉴 번호. 대메뉴는 비운다")
        Long parentId,

        @NotBlank(message = "메뉴명은 필수입니다.")
        @Size(max = 20, message = "메뉴명은 20자 이하여야 합니다.")
        String title,

        @NotNull(message = "주소는 필수입니다.")
        @Size(max = 200, message = "주소는 200자 이하여야 합니다.")
        @Pattern(regexp = "^(/[a-z0-9]+(-[a-z0-9]+)*)+$",
                message = "주소는 /로 시작하고 영문 소문자, 숫자, 하이픈(-)만 쓸 수 있습니다.")
        @Schema(example = "/receivables/list")
        String path,

        @NotNull(message = "사용 여부는 필수입니다.")
        Boolean used
) {
}
