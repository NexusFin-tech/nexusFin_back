package com.loanproject.member.api.dto;

import com.loanproject.member.domain.Member;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MemberResponse(
        Long memberId,
        String loginId,
        String name,
        String phone,
        LocalDate birthDate,
        String email,
        String zipCode,
        String address,
        String addressDetail,
        String status,
        LocalDateTime createdAt
) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getLoginId(), member.getName(), member.getPhone(),
                member.getBirthDate(), member.getEmail(), member.getZipCode(), member.getAddress(),
                member.getAddressDetail(), member.getStatus(), member.getCreatedAt());
    }
}
