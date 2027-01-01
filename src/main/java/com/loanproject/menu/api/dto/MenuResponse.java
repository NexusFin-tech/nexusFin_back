package com.loanproject.menu.api.dto;

import com.loanproject.menu.domain.Menu;
import io.swagger.v3.oas.annotations.media.Schema;

public record MenuResponse(
        Long menuId,
        @Schema(description = "상위메뉴 번호. 대메뉴는 null") Long parentId,
        String title,
        @Schema(description = "화면 주소", example = "/receivables/list") String path,
        @Schema(description = "false 면 메뉴에서 숨긴다") boolean used
) {

    public static MenuResponse from(Menu menu) {
        return new MenuResponse(menu.getId(), menu.getParentId(), menu.getTitle(), menu.getPath(), menu.isUsed());
    }
}
