package com.loanproject.menu.application;

import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.member.application.MemberService;
import com.loanproject.menu.api.dto.MenuPermissionRequest;
import com.loanproject.menu.api.dto.MenuPermissionResponse;
import com.loanproject.menu.domain.Menu;
import com.loanproject.menu.domain.MenuRepository;
import com.loanproject.organization.application.OrganizationService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MenuPermissionService {

    private static final String PERMISSION_PATH = "/system/permissions";

    private final MenuRepository menuRepository;
    private final MenuAccessService menuAccessService;
    private final MemberService memberService;
    private final OrganizationService organizationService;

    public MenuPermissionService(MenuRepository menuRepository, MenuAccessService menuAccessService,
                                 MemberService memberService, OrganizationService organizationService) {
        this.menuRepository = menuRepository;
        this.menuAccessService = menuAccessService;
        this.memberService = memberService;
        this.organizationService = organizationService;
    }

    public List<MenuPermissionResponse> getPermissions() {
        return menuRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(MenuPermissionResponse::from).toList();
    }

    @Transactional
    public MenuPermissionResponse update(Long menuId, MenuPermissionRequest request, Long memberId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        if (!memberService.existsAll(request.memberIds())) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_FOUND);
        }
        if (!organizationService.existsAll(request.orgIds())) {
            throw new BusinessException(ErrorCode.ORG_NOT_FOUND);
        }
        menu.changePermission(request.restricted(), request.orgIds(), request.memberIds(), memberId);
        // 실수로 자기 자신을 잠그면 되돌릴 수 없으므로 막는다. 예외를 던지면 변경도 되돌려진다.
        if (!menuAccessService.allows(String.valueOf(memberId), PERMISSION_PATH)) {
            throw new BusinessException(ErrorCode.MENU_PERMISSION_SELF_LOCK);
        }
        return MenuPermissionResponse.from(menu);
    }
}
