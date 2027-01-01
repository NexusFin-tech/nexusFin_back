package com.loanproject.menu.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    List<Menu> findAllByOrderBySortOrderAscIdAsc();

    /** parentId 가 null 이면 대메뉴를 찾는다. */
    List<Menu> findByParentIdOrderBySortOrderAscIdAsc(Long parentId);

    Optional<Menu> findByPath(String path);

    boolean existsByParentId(Long parentId);
}
