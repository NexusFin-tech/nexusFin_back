package com.loanproject.menu.application;

import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.menu.api.dto.MenuOrderRequest;
import com.loanproject.menu.api.dto.MenuRequest;
import com.loanproject.menu.api.dto.MenuResponse;
import com.loanproject.menu.domain.Menu;
import com.loanproject.menu.domain.MenuRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MenuService {

    /** 메뉴관리 화면. 이 메뉴가 사라지면 화면에서 되돌릴 수 없으므로 항상 보이게 지킨다. */
    static final String MENU_ADMIN_PATH = "/system/menus";

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<MenuResponse> getMenus() {
        return menuRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(MenuResponse::from).toList();
    }

    @Transactional
    public MenuResponse create(MenuRequest request, Long memberId) {
        if (request.parentId() != null) {
            requireTopMenu(request.parentId());
        }
        requireUniquePath(request.path(), null);
        return MenuResponse.from(save(new Menu(request.parentId(), request.title().strip(), request.path(),
                nextSortOrder(request.parentId()), request.used(), memberId)));
    }

    @Transactional
    public MenuResponse update(Long menuId, MenuRequest request, Long memberId) {
        Menu menu = findMenu(menuId);
        // 대메뉴를 소메뉴로, 소메뉴를 대메뉴로 바꾸지는 않는다. 소메뉴는 다른 대메뉴로 옮길 수 있다.
        if (menu.isTop() != (request.parentId() == null)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        requireUniquePath(request.path(), menuId);
        if (!Objects.equals(menu.getParentId(), request.parentId())) {
            requireTopMenu(request.parentId());
            menu.moveTo(request.parentId(), nextSortOrder(request.parentId()));
        }
        menu.update(request.title().strip(), request.path(), request.used(), memberId);
        save(menu);
        requireMenuAdminVisible();
        return MenuResponse.from(menu);
    }

    @Transactional
    public void changeOrder(MenuOrderRequest request, Long memberId) {
        List<Menu> siblings = menuRepository.findByParentIdOrderBySortOrderAscIdAsc(request.parentId());
        List<Long> menuIds = request.menuIds();
        // 그사이 다른 사람이 메뉴를 추가하거나 지웠으면 순서를 정할 수 없다.
        if (menuIds.size() != siblings.size()
                || !new HashSet<>(menuIds).equals(new HashSet<>(siblings.stream().map(Menu::getId).toList()))) {
            throw new BusinessException(ErrorCode.MENU_CHANGED);
        }
        siblings.forEach(menu -> menu.changeSortOrder(menuIds.indexOf(menu.getId()) + 1, memberId));
    }

    @Transactional
    public void delete(Long menuId) {
        Menu menu = findMenu(menuId);
        if (menuRepository.existsByParentId(menuId)) {
            throw new BusinessException(ErrorCode.MENU_HAS_CHILDREN);
        }
        menuRepository.delete(menu);
        menuRepository.flush();
        requireMenuAdminVisible();
    }

    private Menu save(Menu menu) {
        try {
            return menuRepository.saveAndFlush(menu);
        } catch (DataIntegrityViolationException e) {
            // 동시에 저장해 아래의 중복 검사를 통과한 경우 유니크 제약이 마지막으로 막는다.
            if (String.valueOf(e.getMessage()).toLowerCase().contains("uk_menu_info_path")) {
                throw new BusinessException(ErrorCode.DUPLICATE_MENU_PATH);
            }
            throw e;
        }
    }

    private Menu findMenu(Long menuId) {
        return menuRepository.findById(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
    }

    private void requireTopMenu(Long menuId) {
        if (!findMenu(menuId).isTop()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
    }

    private void requireUniquePath(String path, Long menuId) {
        menuRepository.findByPath(path).filter(menu -> !menu.getId().equals(menuId)).ifPresent(menu -> {
            throw new BusinessException(ErrorCode.DUPLICATE_MENU_PATH);
        });
    }

    /** 예외를 던지면 트랜잭션이 되돌려져 변경이 저장되지 않는다. */
    private void requireMenuAdminVisible() {
        boolean visible = menuRepository.findByPath(MENU_ADMIN_PATH)
                .filter(menu -> menu.isUsed() && (menu.isTop() || findMenu(menu.getParentId()).isUsed()))
                .isPresent();
        if (!visible) {
            throw new BusinessException(ErrorCode.MENU_ADMIN_REQUIRED);
        }
    }

    private int nextSortOrder(Long parentId) {
        return menuRepository.findByParentIdOrderBySortOrderAscIdAsc(parentId).stream()
                .mapToInt(Menu::getSortOrder).max().orElse(0) + 1;
    }
}
