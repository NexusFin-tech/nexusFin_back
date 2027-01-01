package com.loanproject.member.api.dto;

import com.loanproject.member.domain.Member;
import java.time.LocalDateTime;

/** 직원 목록용. 생년월일, 주소처럼 목록에 필요 없는 개인정보는 담지 않는다. */
public record MemberListItem(
        Long memberId,
        String loginId,
        String name,
        String phone,
        String email,
        String status,
        LocalDateTime createdAt
) {

    public static MemberListItem from(Member member) {
        return new MemberListItem(member.getId(), member.getLoginId(), member.getName(), member.getPhone(),
                member.getEmail(), member.getStatus(), member.getCreatedAt());
    }
}
