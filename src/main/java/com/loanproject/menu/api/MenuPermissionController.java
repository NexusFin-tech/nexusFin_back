package com.loanproject.menu.api;

import com.loanproject.menu.api.dto.MenuPermissionRequest;
import com.loanproject.menu.api.dto.MenuPermissionResponse;
import com.loanproject.menu.application.MenuPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "메뉴 권한")
@RestController
@RequestMapping("/api/menu-permissions")
@PreAuthorize("@menuAccess.allows(authentication.name, '/system/permissions')")
public class MenuPermissionController {

    private final MenuPermissionService menuPermissionService;

    public MenuPermissionController(MenuPermissionService menuPermissionService) {
        this.menuPermissionService = menuPermissionService;
    }

    @Operation(summary = "메뉴별 권한 조회")
    @GetMapping
    public List<MenuPermissionResponse> list() {
        return menuPermissionService.getPermissions();
    }

    @Operation(summary = "메뉴 권한 변경", description = "본인이 권한관리를 쓸 수 없게 되는 변경은 거부한다.")
    @PutMapping("/{menuId}")
    public MenuPermissionResponse update(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                         @PathVariable Long menuId,
                                         @Valid @RequestBody MenuPermissionRequest request) {
        return menuPermissionService.update(menuId, request, Long.valueOf(jwt.getSubject()));
    }
}
