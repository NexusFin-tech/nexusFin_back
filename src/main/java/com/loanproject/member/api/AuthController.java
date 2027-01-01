package com.loanproject.member.api;

import com.loanproject.member.api.dto.LoginRequest;
import com.loanproject.member.api.dto.LoginResponse;
import com.loanproject.member.application.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "인증")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "로그인", description = "Access Token(3시간)을 발급한다.")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "로그인 시간 초기화", description = "유효한 토큰으로 호출하면 만료 시간이 처음부터 다시 시작되는 새 Access Token 을 발급한다.")
    @PostMapping("/extend")
    public LoginResponse extend(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return authService.extend(Long.valueOf(jwt.getSubject()));
    }
}
