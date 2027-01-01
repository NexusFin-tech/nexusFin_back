package com.loanproject.menu.domain;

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
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.BatchSize;

/** 메뉴. 대메뉴(parentId 없음)와 소메뉴 두 단계만 쓴다. */
@Entity
@Table(name = "menu_info")
public class Menu extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "no")
    private Long id;

    @Column(name = "parent_no")
    private Long parentId;

    @Column(name = "title", nullable = false, length = 50)
    private String title;

    @Column(name = "path", nullable = false, unique = true, length = 200)
    private String path;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "use_yn", nullable = false, length = 1)
    private String useYn;

    @Column(name = "auth_yn", nullable = false, length = 1)
    private String authYn;

    @Column(name = "save_id", updatable = false)
    private Long createdBy;

    @Column(name = "update_id")
    private Long updatedBy;

    @ElementCollection
    @CollectionTable(name = "menu_org_auth", joinColumns = @JoinColumn(name = "menu_no"))
    @Column(name = "org_no", nullable = false)
    @BatchSize(size = 100)
    private Set<Long> orgIds = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "menu_user_auth", joinColumns = @JoinColumn(name = "menu_no"))
    @Column(name = "user_no", nullable = false)
    @BatchSize(size = 100)
    private Set<Long> memberIds = new HashSet<>();

    protected Menu() {
    }

    public Menu(Long parentId, String title, String path, int sortOrder, boolean used, Long memberId) {
        this.parentId = parentId;
        this.title = title;
        this.path = path;
        this.sortOrder = sortOrder;
        this.useYn = toYn(used);
        this.authYn = toYn(false);
        this.createdBy = memberId;
    }

    public void update(String title, String path, boolean used, Long memberId) {
        this.title = title;
        this.path = path;
        this.useYn = toYn(used);
        this.updatedBy = memberId;
    }

    public void changePermission(boolean restricted, Set<Long> orgIds, Set<Long> memberIds, Long changedBy) {
        this.authYn = toYn(restricted);
        this.orgIds.retainAll(orgIds);
        this.orgIds.addAll(orgIds);
        this.memberIds.retainAll(memberIds);
        this.memberIds.addAll(memberIds);
        this.updatedBy = changedBy;
    }

    public void moveTo(Long parentId, int sortOrder) {
        this.parentId = parentId;
        this.sortOrder = sortOrder;
    }

    public void changeSortOrder(int sortOrder, Long memberId) {
        if (this.sortOrder != sortOrder) {
            this.sortOrder = sortOrder;
            this.updatedBy = memberId;
        }
    }

    public boolean isTop() {
        return parentId == null;
    }

    public boolean isUsed() {
        return "Y".equals(useYn);
    }

    /** 지정한 조직과 직원만 쓸 수 있는지. */
    public boolean isRestricted() {
        return "Y".equals(authYn);
    }

    public Set<Long> getOrgIds() {
        return orgIds;
    }

    public Set<Long> getMemberIds() {
        return memberIds;
    }

    public Long getId() {
        return id;
    }

    public Long getParentId() {
        return parentId;
    }

    public String getTitle() {
        return title;
    }

    public String getPath() {
        return path;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    private static String toYn(boolean used) {
        return used ? "Y" : "N";
    }
}
