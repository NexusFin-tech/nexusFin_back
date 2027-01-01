package com.loanproject.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.loanproject.IntegrationTest;
import com.loanproject.menu.domain.Menu;
import com.loanproject.menu.domain.MenuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** 마이그레이션이 넣은 기본 메뉴로 확인한다. 테스트가 끝나면 되돌린다. */
@Transactional
class MenuIntegrationTest extends IntegrationTest {

    private static final long MEMBER_ID = 9001;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("INSERT INTO users (no, login_id, password_hash, name, phone) "
                + "VALUES (?, 'menutester', 'x', '메뉴담당', '01000000000')", MEMBER_ID);
    }

    @Test
    @DisplayName("메뉴 목록: 기본 메뉴를 조회하고 토큰이 없으면 401")
    void list() throws Exception {
        mockMvc.perform(get("/api/menus").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.path == '/system/menus')].title").value("메뉴관리"));
        mockMvc.perform(get("/api/menus")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("메뉴 등록: 맨 뒤에 추가하고, 주소가 겹치면 409, 형식이 틀리면 400")
    void create() throws Exception {
        send(post("/api/menus"), body(id("/hr"), "휴가관리", "/hr/vacations", true)).andExpect(status().isCreated());
        assertThat(menuRepository.findByPath("/hr/vacations").orElseThrow().getSortOrder()).isEqualTo(3);

        send(post("/api/menus"), body(id("/hr"), "중복", "/hr/list", true))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_MENU_PATH"));
        send(post("/api/menus"), body(null, "잘못", "https://example.com", true)).andExpect(status().isBadRequest());
        send(post("/api/menus"), body(id("/hr/list"), "3단계", "/hr/list/x", true)).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("메뉴 수정: 이름을 바꾸고 다른 대메뉴의 맨 뒤로 옮긴다")
    void update() throws Exception {
        send(put("/api/menus/" + id("/notices/1")), body(id("/hr"), "사내 공지", "/notices/1", false))
                .andExpect(status().isOk()).andExpect(jsonPath("$.used").value(false));
        Menu menu = menuRepository.findByPath("/notices/1").orElseThrow();
        assertThat(menu.getParentId()).isEqualTo(id("/hr"));
        assertThat(menu.getSortOrder()).isEqualTo(3);
    }

    @Test
    @DisplayName("순서 변경: 형제 메뉴가 모두 있어야 한다")
    void changeOrder() throws Exception {
        long first = id("/legal/1");
        long second = id("/legal/2");
        long third = id("/legal/3");
        send(put("/api/menus/order"), order(id("/legal"), third + "," + first + "," + second))
                .andExpect(status().isNoContent());
        assertThat(menuRepository.findByParentIdOrderBySortOrderAscIdAsc(id("/legal")))
                .extracting(Menu::getId).containsExactly(third, first, second);

        send(put("/api/menus/order"), order(id("/legal"), third + "," + first)).andExpect(status().isConflict());
        send(put("/api/menus/order"), order(id("/legal"), third + "," + first + "," + first))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("메뉴 삭제: 하위 메뉴가 있으면 409")
    void deleteMenu() throws Exception {
        send(delete("/api/menus/" + id("/hr")), "").andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MENU_HAS_CHILDREN"));
        send(delete("/api/menus/" + id("/legal/3")), "").andExpect(status().isNoContent());
        assertThat(menuRepository.findByPath("/legal/3")).isEmpty();
    }

    @Test
    @DisplayName("메뉴관리는 숨길 수 없다")
    void hideMenuAdmin() throws Exception {
        send(put("/api/menus/" + id("/system")), body(null, "시스템설정", "/system", false))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("MENU_ADMIN_REQUIRED"));
    }

    @Test
    @DisplayName("메뉴 권한: 지정한 조직의 하위 조직 직원만 쓸 수 있고, 나머지는 메뉴와 API 가 모두 막힌다")
    void permission() throws Exception {
        jdbcTemplate.update("INSERT INTO org_info (no, name) VALUES (9001, '본부')");
        jdbcTemplate.update("INSERT INTO org_info (no, parent_no, name) VALUES (9002, 9001, '팀')");
        send(put("/api/menu-permissions/" + id("/receivables")), permission("9001", "")).andExpect(status().isOk());
        menuRepository.flush();

        send(get("/api/loans"), "").andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        send(get("/api/menus"), "").andExpect(jsonPath("$[?(@.path == '/receivables/list')]").isEmpty());

        send(put("/api/organizations/9002/members"), "{\"memberIds\":[" + MEMBER_ID + "]}").andExpect(status().isOk());
        send(get("/api/loans"), "").andExpect(status().isOk());
    }

    @Test
    @DisplayName("본인이 권한관리를 쓸 수 없게 되는 변경은 409")
    void permissionSelfLock() throws Exception {
        send(put("/api/menu-permissions/" + id("/system")), permission("", ""))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("MENU_PERMISSION_SELF_LOCK"));
    }

    private static String permission(String orgIds, String memberIds) {
        return "{\"restricted\":true,\"orgIds\":[%s],\"memberIds\":[%s]}".formatted(orgIds, memberIds);
    }

    private long id(String path) {
        return menuRepository.findByPath(path).orElseThrow().getId();
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String body(Long parentId, String title, String path, boolean used) {
        return "{\"parentId\":%s,\"title\":\"%s\",\"path\":\"%s\",\"used\":%s}".formatted(parentId, title, path, used);
    }

    private static String order(long parentId, String menuIds) {
        return "{\"parentId\":%d,\"menuIds\":[%s]}".formatted(parentId, menuIds);
    }
}
