package com.loanproject.menu.api.dto;

import com.loanproject.menu.domain.Menu;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record MenuPermissionResponse(
        Long menuId,
        Long parentId,
        String title,
        boolean used,
        @Schema(description = "false 면 전체 직원, true 면 지정한 조직과 직원만 쓸 수 있다") boolean restricted,
        @Schema(description = "권한을 준 조직. 하위 조직에도 적용된다") List<Long> orgIds,
        @Schema(description = "권한을 준 직원") List<Long> memberIds
) {

    public static MenuPermissionResponse from(Menu menu) {
        return new MenuPermissionResponse(menu.getId(), menu.getParentId(), menu.getTitle(), menu.isUsed(),
                menu.isRestricted(), menu.getOrgIds().stream().sorted().toList(),
                menu.getMemberIds().stream().sorted().toList());
    }
}
