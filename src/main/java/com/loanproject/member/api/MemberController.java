package com.loanproject.member.api;

import com.loanproject.member.api.dto.ChangePasswordRequest;
import com.loanproject.member.api.dto.MemberListItem;
import com.loanproject.member.api.dto.MemberResponse;
import com.loanproject.member.api.dto.PasswordResetResponse;
import com.loanproject.member.api.dto.SignupRequest;
import com.loanproject.member.api.dto.UpdateMemberRequest;
import com.loanproject.member.application.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
    // 조직관리와 권한관리에서도 직원을 고를 때 쓴다.
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/list', '/hr/organizations', '/system/permissions')")
    @GetMapping
    public List<MemberListItem> list() {
        return memberService.getMembers();
    }

    @Operation(summary = "직원 등록")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/list')")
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

    @Operation(summary = "내 비밀번호 변경")
    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ChangePasswordRequest request) {
        memberService.changePassword(Long.valueOf(jwt.getSubject()), request);
    }

    @Operation(summary = "직원 정보 조회")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/list')")
    @GetMapping("/{memberId}")
    public MemberResponse get(@PathVariable Long memberId) {
        return memberService.getMember(memberId);
    }

    @Operation(summary = "직원 정보 수정", description = "보내지 않은 선택 항목은 비워진다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/list')")
    @PutMapping("/{memberId}")
    public MemberResponse update(@PathVariable Long memberId, @Valid @RequestBody UpdateMemberRequest request) {
        return memberService.updateMember(memberId, request);
    }

    @Operation(summary = "직원 비밀번호 초기화", description = "무작위 임시 비밀번호로 바꾸고 응답으로 한 번만 알려준다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/list')")
    @PostMapping("/{memberId}/password-reset")
    public PasswordResetResponse resetPassword(@PathVariable Long memberId) {
        return memberService.resetPassword(memberId);
    }
}
