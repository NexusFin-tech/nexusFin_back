package com.loanproject.organization.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    List<Organization> findAllByOrderById();

    boolean existsByParentId(Long parentId);
}
