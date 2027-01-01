package com.loanproject.member.application;

import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.global.security.JwtProvider;
import com.loanproject.member.api.dto.LoginRequest;
import com.loanproject.member.api.dto.LoginResponse;
import com.loanproject.member.domain.Member;
import com.loanproject.member.domain.MemberRepository;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final String dummyHash;

    public AuthService(MemberRepository memberRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public LoginResponse login(LoginRequest request) {
        Member member = memberRepository.findByLoginId(request.loginId()).orElse(null);
        // 아이디가 없어도 해시 비교를 수행해, 응답 시간 차이로 아이디 존재 여부가 드러나지 않게 한다.
        String hash = member != null ? member.getPasswordHash() : dummyHash;
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);
        if (member == null || !passwordMatches || !member.isNormal()) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        return issue(member);
    }

    /** 그 사이 삭제되거나 정상이 아니게 된 회원은 연장하지 않는다. */
    public LoginResponse extend(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .filter(Member::isNormal)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        return issue(member);
    }

    private LoginResponse issue(Member member) {
        return new LoginResponse(
                jwtProvider.createAccessToken(member.getId()),
                "Bearer",
                jwtProvider.getAccessTokenExpiration().toSeconds());
    }
}
