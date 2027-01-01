package com.loanproject.organization.api.dto;

import com.loanproject.organization.domain.Organization;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record OrganizationResponse(
        Long orgId,
        @Schema(description = "상위조직 번호. 최상위는 null") Long parentId,
        String name,
        @Schema(description = "소속 직원 번호") List<Long> memberIds
) {

    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(organization.getId(), organization.getParentId(), organization.getName(),
                organization.getMemberIds().stream().sorted().toList());
    }
}
