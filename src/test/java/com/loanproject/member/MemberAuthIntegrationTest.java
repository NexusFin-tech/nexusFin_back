package com.loanproject.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.loanproject.IntegrationTest;
import com.loanproject.member.domain.Member;
import com.loanproject.member.domain.MemberRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.ResultActions;

class MemberAuthIntegrationTest extends IntegrationTest {

    private static final String LOGIN_ID = "hong1234";
    private static final String PASSWORD = "password123";
    private static final String EMAIL = "hong@example.com";

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanUp() {
        memberRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("회원가입 성공: 201, 비밀번호는 BCrypt 로 저장되고 응답에 포함되지 않는다")
    void signup() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.memberId").isNumber())
                .andExpect(jsonPath("$.loginId").value(LOGIN_ID))
                .andExpect(jsonPath("$.status").value("01"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(content().string(not(containsString(PASSWORD))));

        Member saved = memberRepository.findByLoginId(LOGIN_ID).orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$2").isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, saved.getPasswordHash())).isTrue();
        assertThat(saved.getPhone()).isEqualTo("01012345678");
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("로그인 시간 초기화: 새 토큰을 발급하고, 토큰이 없거나 정상 회원이 아니면 401")
    void extend() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());
        String memberId = String.valueOf(memberRepository.findByLoginId(LOGIN_ID).orElseThrow().getId());

        mockMvc.perform(post("/api/auth/extend").with(jwt().jwt(token -> token.subject(memberId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(10800));
        expectError(mockMvc.perform(post("/api/auth/extend")), 401, "UNAUTHORIZED");

        jdbcTemplate.update("UPDATE users SET status = '99' WHERE no = ?", Long.valueOf(memberId));
        expectError(mockMvc.perform(post("/api/auth/extend").with(jwt().jwt(token -> token.subject(memberId)))),
                401, "UNAUTHORIZED");
    }

    @Test
    @DisplayName("아이디 중복이면 409")
    void signupDuplicateLoginId() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());

        expectError(signup(LOGIN_ID, PASSWORD, "other@example.com"), 409, "DUPLICATE_LOGIN_ID");
    }

    @Test
    @DisplayName("이메일 중복이면 대소문자가 달라도 409")
    void signupDuplicateEmail() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());

        expectError(signup("other1234", PASSWORD, "HONG@example.com"), 409, "DUPLICATE_EMAIL");
    }

    @Test
    @DisplayName("이메일을 비워 두면 여러 명이 가입할 수 있다")
    void signupBlankEmail() throws Exception {
        signup("first1234", PASSWORD, "").andExpect(status().isCreated());
        signup("second1234", PASSWORD, "").andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc1234", "abcdefgh", "12345678", "비밀번호abc123", "abcd 1234"})
    @DisplayName("비밀번호 규칙 위반이면 400, 입력한 비밀번호는 응답에 나오지 않는다")
    void signupInvalidPassword(String password) throws Exception {
        expectError(signup(LOGIN_ID, password, EMAIL), 400, "INVALID_INPUT")
                .andExpect(jsonPath("$.message").value(containsString("비밀번호")))
                .andExpect(content().string(not(containsString(password))));
        assertThat(memberRepository.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1hong", "Hong1234", "hong-1234", "abcdefghijklmnopqrstu"})
    @DisplayName("아이디 형식 위반이면 400")
    void signupInvalidLoginId(String loginId) throws Exception {
        expectError(signup(loginId, PASSWORD, EMAIL), 400, "INVALID_INPUT");
    }

    @Test
    @DisplayName("깨진 JSON 도 공통 에러 형식으로 400")
    void signupMalformedJson() throws Exception {
        expectError(mockMvc.perform(post("/api/members").with(jwt())
                .contentType(MediaType.APPLICATION_JSON).content("{")), 400, "INVALID_INPUT");
    }

    @Test
    @DisplayName("로그인 성공 시 받은 토큰으로 /me 조회 200")
    void loginAndGetMe() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());

        String body = login(LOGIN_ID, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(10800))
                .andReturn().getResponse().getContentAsString();

        getMe(JsonPath.read(body, "$.accessToken"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loginId").value(LOGIN_ID))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("비밀번호 틀림과 없는 아이디는 같은 401 응답")
    void loginFailure() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());
        String message = "아이디 또는 비밀번호가 올바르지 않습니다.";

        expectError(login(LOGIN_ID, "wrong12345"), 401, "LOGIN_FAILED")
                .andExpect(jsonPath("$.message").value(message));
        expectError(login("nobody1234", PASSWORD), 401, "LOGIN_FAILED")
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    @DisplayName("정상 상태가 아닌 회원은 로그인할 수 없다")
    void loginNotNormalMember() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());
        jdbcTemplate.update("UPDATE users SET status = '99' WHERE login_id = ?", LOGIN_ID);

        expectError(login(LOGIN_ID, PASSWORD), 401, "LOGIN_FAILED");
    }

    @Test
    @DisplayName("토큰 없이 /me 호출 시 401")
    void meWithoutToken() throws Exception {
        expectError(mockMvc.perform(get("/api/members/me")), 401, "UNAUTHORIZED");
    }

    @Test
    @DisplayName("토큰 없이 직원 등록과 목록 조회를 하면 401")
    void membersWithoutToken() throws Exception {
        expectError(mockMvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON).content("{}")), 401, "UNAUTHORIZED");
        expectError(mockMvc.perform(get("/api/members")), 401, "UNAUTHORIZED");
    }

    @Test
    @DisplayName("직원 목록에는 비밀번호, 생년월일, 주소가 나오지 않는다")
    void memberList() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());

        mockMvc.perform(get("/api/members").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].loginId").value(LOGIN_ID))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist())
                .andExpect(jsonPath("$[0].birthDate").doesNotExist())
                .andExpect(jsonPath("$[0].address").doesNotExist());
    }

    @Test
    @DisplayName("비밀번호 변경: 현재 비밀번호가 틀리면 400, 맞으면 새 비밀번호로만 로그인된다")
    void changePassword() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());
        String subject = String.valueOf(memberId());

        expectError(changePassword(subject, "wrong12345", "newpass123"), 400, "PASSWORD_MISMATCH");
        expectError(changePassword(subject, PASSWORD, "short1"), 400, "INVALID_INPUT");
        changePassword(subject, PASSWORD, "newpass123").andExpect(status().isNoContent());

        expectError(login(LOGIN_ID, PASSWORD), 401, "LOGIN_FAILED");
        login(LOGIN_ID, "newpass123").andExpect(status().isOk());
    }

    @Test
    @DisplayName("비밀번호 초기화: 응답으로 받은 임시 비밀번호로만 로그인된다")
    void resetPassword() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());

        String body = mockMvc.perform(post("/api/members/" + memberId() + "/password-reset").with(jwt()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        expectError(login(LOGIN_ID, PASSWORD), 401, "LOGIN_FAILED");
        login(LOGIN_ID, JsonPath.read(body, "$.temporaryPassword")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("직원 정보 수정: 내 이메일은 그대로 둘 수 있고 다른 직원의 이메일이면 409")
    void updateMember() throws Exception {
        signup(LOGIN_ID, PASSWORD, EMAIL).andExpect(status().isCreated());
        signup("other1234", PASSWORD, "other@example.com").andExpect(status().isCreated());

        updateMember(memberId(), EMAIL).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("김철수"))
                .andExpect(jsonPath("$.phone").value("01099998888"))
                .andExpect(jsonPath("$.loginId").value(LOGIN_ID));
        expectError(updateMember(memberId(), "other@example.com"), 409, "DUPLICATE_EMAIL");
        expectError(updateMember(-1L, ""), 404, "MEMBER_NOT_FOUND");
    }

    @Test
    @DisplayName("위조되거나 만료된 토큰이면 401")
    void meWithInvalidToken() throws Exception {
        expectError(getMe("not.a.token"), 401, "UNAUTHORIZED");

        Instant issuedAt = Instant.now().minusSeconds(7200);
        JwtClaimsSet expired = JwtClaimsSet.builder().issuer("nexusfin-back").subject("1")
                .issuedAt(issuedAt).expiresAt(issuedAt.plusSeconds(1800)).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), expired)).getTokenValue();
        expectError(getMe(token), 401, "UNAUTHORIZED");
    }

    @Test
    @DisplayName("Swagger 문서는 인증 없이 열리고 JWT 스킴을 포함한다")
    void apiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/members/me'].get").exists());
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    private ResultActions signup(String loginId, String password, String email) throws Exception {
        return mockMvc.perform(post("/api/members").with(jwt()).contentType(MediaType.APPLICATION_JSON).content("""
                {"loginId":"%s","password":"%s","name":"홍길동","phone":"010-1234-5678",
                 "birthDate":"1995-03-15","email":"%s"}
                """.formatted(loginId, password, email)));
    }

    private ResultActions login(String loginId, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"loginId":"%s","password":"%s"}
                """.formatted(loginId, password)));
    }

    private Long memberId() {
        return memberRepository.findByLoginId(LOGIN_ID).orElseThrow().getId();
    }

    private ResultActions changePassword(String subject, String current, String next) throws Exception {
        return mockMvc.perform(put("/api/members/me/password").with(jwt().jwt(token -> token.subject(subject)))
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"currentPassword":"%s","newPassword":"%s"}
                """.formatted(current, next)));
    }

    private ResultActions updateMember(Long memberId, String email) throws Exception {
        return mockMvc.perform(put("/api/members/" + memberId).with(jwt())
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"김철수","phone":"010-9999-8888","email":"%s"}
                """.formatted(email)));
    }

    private ResultActions getMe(String token) throws Exception {
        return mockMvc.perform(get("/api/members/me").header("Authorization", "Bearer " + token));
    }

    private static ResultActions expectError(ResultActions actions, int status, String code) throws Exception {
        return actions.andExpect(status().is(status))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
