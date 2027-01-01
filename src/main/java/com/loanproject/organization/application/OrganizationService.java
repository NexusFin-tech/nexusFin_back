package com.loanproject.organization.application;

import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.member.application.MemberService;
import com.loanproject.organization.api.dto.OrganizationRequest;
import com.loanproject.organization.api.dto.OrganizationResponse;
import com.loanproject.organization.domain.Organization;
import com.loanproject.organization.domain.OrganizationRepository;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final MemberService memberService;

    public OrganizationService(OrganizationRepository organizationRepository, MemberService memberService) {
        this.organizationRepository = organizationRepository;
        this.memberService = memberService;
    }

    public List<OrganizationResponse> getOrganizations() {
        return organizationRepository.findAllByOrderById().stream().map(OrganizationResponse::from).toList();
    }

    /** 직원이 속한 조직과 그 상위 조직을 모두 돌려준다. 소속이 없으면 비어 있다. */
    public Set<Long> getOrgPath(Long memberId) {
        List<Organization> all = organizationRepository.findAllByOrderById();
        return all.stream().filter(org -> org.getMemberIds().contains(memberId)).findFirst()
                .map(org -> pathOf(org.getId(), all))
                .orElse(Set.of());
    }

    public boolean existsAll(Collection<Long> orgIds) {
        return organizationRepository.findAllById(orgIds).size() == orgIds.size();
    }

    @Transactional
    public OrganizationResponse create(OrganizationRequest request, Long memberId) {
        if (request.parentId() != null) {
            findOrganization(request.parentId());
        }
        return OrganizationResponse.from(organizationRepository.saveAndFlush(
                new Organization(request.parentId(), request.name().strip(), memberId)));
    }

    @Transactional
    public OrganizationResponse update(Long orgId, OrganizationRequest request, Long memberId) {
        Organization organization = findOrganization(orgId);
        if (request.parentId() != null) {
            findOrganization(request.parentId());
            // 자기 자신이나 하위 조직 밑으로 옮기면 조직도가 끊긴다.
            if (pathOf(request.parentId(), organizationRepository.findAllByOrderById()).contains(orgId)) {
                throw new BusinessException(ErrorCode.ORG_CYCLE);
            }
        }
        organization.update(request.parentId(), request.name().strip(), memberId);
        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse changeMembers(Long orgId, Set<Long> memberIds, Long changedBy) {
        Organization organization = findOrganization(orgId);
        if (!memberService.existsAll(memberIds)) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_FOUND);
        }
        // 한 조직에만 속할 수 있으므로 다른 조직에서 먼저 뺀다.
        organizationRepository.findAllByOrderById().stream()
                .filter(other -> !other.getId().equals(orgId))
                .forEach(other -> other.removeMembers(memberIds));
        organizationRepository.flush();
        organization.changeMembers(memberIds, changedBy);
        return OrganizationResponse.from(organization);
    }

    @Transactional
    public void delete(Long orgId) {
        Organization organization = findOrganization(orgId);
        if (organizationRepository.existsByParentId(orgId) || !organization.getMemberIds().isEmpty()) {
            throw new BusinessException(ErrorCode.ORG_NOT_EMPTY);
        }
        organizationRepository.delete(organization);
    }

    private Organization findOrganization(Long orgId) {
        return organizationRepository.findById(orgId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORG_NOT_FOUND));
    }

    private static Set<Long> pathOf(Long orgId, List<Organization> all) {
        Map<Long, Organization> byId = all.stream()
                .collect(Collectors.toMap(Organization::getId, Function.identity()));
        Set<Long> path = new HashSet<>();
        // add 가 false 면 이미 지나온 조직이다. 데이터가 꼬여 있어도 무한히 돌지 않게 멈춘다.
        for (Long id = orgId; id != null && path.add(id); ) {
            id = byId.get(id).getParentId();
        }
        return path;
    }
}
