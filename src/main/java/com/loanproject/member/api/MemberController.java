package com.loanproject.member.api;

import com.loanproject.member.api.dto.MemberListItem;
import com.loanproject.member.api.dto.MemberResponse;
import com.loanproject.member.api.dto.SignupRequest;
import com.loanproject.member.application.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "회원")
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @Operation(summary = "직원 목록 조회")
    @GetMapping
    public List<MemberListItem> list() {
        return memberService.getMembers();
    }

    @Operation(summary = "직원 등록")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest request) {
        return memberService.signup(request);
    }

    @Operation(summary = "내 정보 조회")
    @GetMapping("/me")
    public MemberResponse me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return memberService.getMember(Long.valueOf(jwt.getSubject()));
    }
}
