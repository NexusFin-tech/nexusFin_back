package com.loanproject.organization.api;

import com.loanproject.organization.api.dto.OrganizationMembersRequest;
import com.loanproject.organization.api.dto.OrganizationRequest;
import com.loanproject.organization.api.dto.OrganizationResponse;
import com.loanproject.organization.application.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "조직")
@RestController
@RequestMapping("/api/organizations")
@PreAuthorize("@menuAccess.allows(authentication.name, '/hr/organizations')")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @Operation(summary = "조직 목록 조회")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/hr/organizations', '/system/permissions')")
    @GetMapping
    public List<OrganizationResponse> list() {
        return organizationService.getOrganizations();
    }

    @Operation(summary = "조직 등록")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse create(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody OrganizationRequest request) {
        return organizationService.create(request, Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "조직 수정")
    @PutMapping("/{orgId}")
    public OrganizationResponse update(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                       @PathVariable Long orgId, @Valid @RequestBody OrganizationRequest request) {
        return organizationService.update(orgId, request, Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "소속 직원 변경", description = "다른 조직에 있던 직원은 이 조직으로 옮겨진다.")
    @PutMapping("/{orgId}/members")
    public OrganizationResponse changeMembers(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                              @PathVariable Long orgId,
                                              @Valid @RequestBody OrganizationMembersRequest request) {
        return organizationService.changeMembers(orgId, request.memberIds(), Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "조직 삭제", description = "하위 조직이나 소속 직원이 있으면 삭제할 수 없다.")
    @DeleteMapping("/{orgId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long orgId) {
        organizationService.delete(orgId);
    }
}
