package com.loanproject.member.application;

import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.member.api.dto.MemberListItem;
import com.loanproject.member.api.dto.MemberResponse;
import com.loanproject.member.api.dto.SignupRequest;
import com.loanproject.member.domain.Member;
import com.loanproject.member.domain.MemberRepository;
import java.util.List;
import java.util.Locale;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        String email = normalizeEmail(request.email());
        if (memberRepository.existsByLoginId(request.loginId())) {
            throw new BusinessException(ErrorCode.DUPLICATE_LOGIN_ID);
        }
        if (email != null && memberRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        Member member = new Member(
                request.loginId(),
                passwordEncoder.encode(request.password()),
                request.name(),
                request.phone().replace("-", ""),
                request.birthDate(),
                email,
                request.zipCode(),
                request.address(),
                request.addressDetail());
        try {
            return MemberResponse.from(memberRepository.saveAndFlush(member));
        } catch (DataIntegrityViolationException e) {
            // 동시 가입으로 위의 중복 검사를 통과한 경우 유니크 제약이 마지막으로 막는다.
            throw toDuplicateException(e);
        }
    }

    public List<MemberListItem> getMembers() {
        return memberRepository.findAll(Sort.by("id")).stream().map(MemberListItem::from).toList();
    }

    public MemberResponse getMember(Long memberId) {
        return memberRepository.findById(memberId)
                .map(MemberResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }

    /** 빈 문자열은 미입력으로 보고, 대소문자만 다른 중복 가입을 막기 위해 소문자로 저장한다. */
    private static String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.toLowerCase(Locale.ROOT);
    }

    private static RuntimeException toDuplicateException(DataIntegrityViolationException e) {
        if (e.getCause() instanceof ConstraintViolationException violation && violation.getConstraintName() != null) {
            // Oracle 은 제약조건 이름을 대문자로 돌려준다.
            String constraint = violation.getConstraintName().toLowerCase(Locale.ROOT);
            if (constraint.contains("uk_users_login_id")) {
                return new BusinessException(ErrorCode.DUPLICATE_LOGIN_ID);
            }
            if (constraint.contains("uk_users_email")) {
                return new BusinessException(ErrorCode.DUPLICATE_EMAIL);
            }
        }
        return e;
    }
}
