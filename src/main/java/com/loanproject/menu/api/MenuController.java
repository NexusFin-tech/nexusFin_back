package com.loanproject.menu.api;

import com.loanproject.menu.api.dto.MenuOrderRequest;
import com.loanproject.menu.api.dto.MenuRequest;
import com.loanproject.menu.api.dto.MenuResponse;
import com.loanproject.menu.application.MenuAccessService;
import com.loanproject.menu.application.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "메뉴")
@RestController
@RequestMapping("/api/menus")
public class MenuController {

    private final MenuService menuService;
    private final MenuAccessService menuAccessService;

    public MenuController(MenuService menuService, MenuAccessService menuAccessService) {
        this.menuService = menuService;
        this.menuAccessService = menuAccessService;
    }

    @Operation(summary = "내가 쓸 수 있는 메뉴 조회", description = "숨긴 메뉴와 권한이 없는 메뉴는 빠진다.")
    @GetMapping
    public List<MenuResponse> myMenus(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return menuAccessService.getMyMenus(jwt.getSubject());
    }

    @Operation(summary = "전체 메뉴 조회", description = "숨긴 메뉴까지 정렬순서대로 조회한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/system/menus')")
    @GetMapping("/all")
    public List<MenuResponse> list() {
        return menuService.getMenus();
    }

    @Operation(summary = "메뉴 등록", description = "같은 상위메뉴의 맨 뒤에 추가한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/system/menus')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuResponse create(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody MenuRequest request) {
        return menuService.create(request, Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "메뉴 순서 변경")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/system/menus')")
    @PutMapping("/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeOrder(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                            @Valid @RequestBody MenuOrderRequest request) {
        menuService.changeOrder(request, Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "메뉴 수정")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/system/menus')")
    @PutMapping("/{menuId}")
    public MenuResponse update(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                               @PathVariable Long menuId, @Valid @RequestBody MenuRequest request) {
        return menuService.update(menuId, request, Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "메뉴 삭제", description = "하위 메뉴가 있으면 삭제할 수 없다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/system/menus')")
    @DeleteMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long menuId) {
        menuService.delete(menuId);
    }
}
