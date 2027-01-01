package com.loanproject.menu.application;

import com.loanproject.member.application.MemberService;
import com.loanproject.menu.api.dto.MenuResponse;
import com.loanproject.menu.domain.Menu;
import com.loanproject.menu.domain.MenuRepository;
import com.loanproject.organization.application.OrganizationService;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 직원이 쓸 수 있는 메뉴를 정한다. 메뉴바에 보이는 것과 API 를 호출할 수 있는 것이 항상 같다.
 * 컨트롤러는 {@code @PreAuthorize("@menuAccess.allows(authentication.name, '화면 주소')")} 로 쓴다.
 */
@Service("menuAccess")
@Transactional(readOnly = true)
public class MenuAccessService {

    private final MenuRepository menuRepository;
    private final MemberService memberService;
    private final OrganizationService organizationService;

    public MenuAccessService(MenuRepository menuRepository, MemberService memberService,
                             OrganizationService organizationService) {
        this.menuRepository = menuRepository;
        this.memberService = memberService;
        this.organizationService = organizationService;
    }

    /** 주소 중 하나라도 쓸 수 있는지. */
    public boolean allows(String memberId, String... paths) {
        Collection<String> wanted = List.of(paths);
        return allowedMenus(menuRepository.findAllByOrderBySortOrderAscIdAsc(), toId(memberId)).stream()
                .anyMatch(menu -> wanted.contains(menu.getPath()));
    }

    public List<MenuResponse> getMyMenus(String memberId) {
        List<Menu> all = menuRepository.findAllByOrderBySortOrderAscIdAsc();
        List<Menu> allowed = allowedMenus(all, toId(memberId));
        Set<Long> withChildren = parentIds(all);
        Set<Long> withAllowedChildren = parentIds(allowed);
        // 소메뉴를 하나도 쓸 수 없는 대메뉴는 보여 주지 않는다.
        return allowed.stream()
                .filter(menu -> !withChildren.contains(menu.getId()) || withAllowedChildren.contains(menu.getId()))
                .map(MenuResponse::from).toList();
    }

    private List<Menu> allowedMenus(List<Menu> menus, Long memberId) {
        boolean admin = memberService.isAdmin(memberId);
        Set<Long> orgIds = admin ? Set.of() : organizationService.getOrgPath(memberId);
        Predicate<Menu> allowed = menu -> menu.isUsed()
                && (admin || !menu.isRestricted() || menu.getMemberIds().contains(memberId)
                || !Collections.disjoint(menu.getOrgIds(), orgIds));
        Map<Long, Menu> byId = menus.stream().collect(Collectors.toMap(Menu::getId, Function.identity()));
        // 소메뉴는 대메뉴 권한도 있어야 쓸 수 있다.
        return menus.stream()
                .filter(menu -> allowed.test(menu) && (menu.isTop() || allowed.test(byId.get(menu.getParentId()))))
                .toList();
    }

    private static Set<Long> parentIds(List<Menu> menus) {
        return menus.stream().map(Menu::getParentId).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /** 직원번호가 아닌 토큰은 아무 직원과도 맞지 않는 번호로 본다. */
    private static Long toId(String memberId) {
        try {
            return Long.valueOf(memberId);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
