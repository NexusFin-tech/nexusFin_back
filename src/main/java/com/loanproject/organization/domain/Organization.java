package com.loanproject.organization.domain;

import com.loanproject.global.common.BaseTimeEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.BatchSize;

/** 조직. 직원은 한 조직에만 속한다. */
@Entity
@Table(name = "org_info")
public class Organization extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "parent_no")
    private Long parentId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "save_id", updatable = false)
    private Long createdBy;

    @Column(name = "update_id")
    private Long updatedBy;

    @ElementCollection
    @CollectionTable(name = "org_member", joinColumns = @JoinColumn(name = "org_no"))
    @Column(name = "user_no", nullable = false)
    @BatchSize(size = 100)
    private Set<Long> memberIds = new HashSet<>();

    protected Organization() {
    }

    public Organization(Long parentId, String name, Long memberId) {
        this.parentId = parentId;
        this.name = name;
        this.createdBy = memberId;
    }

    public void update(Long parentId, String name, Long memberId) {
        this.parentId = parentId;
        this.name = name;
        this.updatedBy = memberId;
    }

    public void removeMembers(Collection<Long> memberIds) {
        this.memberIds.removeAll(memberIds);
    }

    public void changeMembers(Set<Long> memberIds, Long changedBy) {
        this.memberIds.retainAll(memberIds);
        this.memberIds.addAll(memberIds);
        this.updatedBy = changedBy;
    }

    public Long getId() {
        return id;
    }

    public Long getParentId() {
        return parentId;
    }

    public String getName() {
        return name;
    }

    public Set<Long> getMemberIds() {
        return memberIds;
    }
}
