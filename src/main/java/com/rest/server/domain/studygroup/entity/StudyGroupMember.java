package com.rest.server.domain.studygroup.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.time.Instant;
import java.util.Objects;

import com.rest.server.global.entity.BaseEntity;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_member")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_member_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private StudyGroupRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudyGroupMemberStatus status;

    @Column(name = "git_root_folder", length = 200)
    private String gitRootFolder;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "joined_at")
    private Instant joinedAt;

    @Builder
    private StudyGroupMember(
            StudyGroupRole role,
            StudyGroupMemberStatus status,
            String gitRootFolder,
            Instant expiresAt,
            Instant joinedAt) {
        this.role = Objects.requireNonNull(role);
        this.status = Objects.requireNonNull(status);
        this.gitRootFolder = gitRootFolder;
        this.expiresAt = expiresAt;
        this.joinedAt = joinedAt;
    }

    public static StudyGroupMember create(
            User user,
            StudyGroup studyGroup,
            StudyGroupRole role,
            StudyGroupMemberStatus status,
            String gitRootFolder,
            Instant expiresAt,
            Instant joinedAt) {
        StudyGroupMember studyGroupMember = StudyGroupMember.builder()
                .role(role)
                .status(status)
                .gitRootFolder(gitRootFolder)
                .expiresAt(expiresAt)
                .joinedAt(joinedAt)
                .build();
        studyGroupMember.associate(user, studyGroup);
        return studyGroupMember;
    }

    public void associate(User user, StudyGroup studyGroup) {
        if (this.user != null || this.studyGroup != null) {
            throw new IllegalStateException("Study group member associations are already assigned");
        }

        User associatedUser = Objects.requireNonNull(user);
        StudyGroup associatedStudyGroup = Objects.requireNonNull(studyGroup);
        this.user = associatedUser;
        this.studyGroup = associatedStudyGroup;
        this.user.addStudyGroupMember(this);
        this.studyGroup.addStudyGroupMember(this);
    }

    public void accept() {
        this.status = StudyGroupMemberStatus.ACTIVE;
        this.joinedAt = Instant.now();
    }

    public void reject() {
        this.status = StudyGroupMemberStatus.REJECTED;
    }

    public void becomeOwner() {
        this.role = StudyGroupRole.OWNER;
    }

    public void becomeMember() {
        this.role = StudyGroupRole.MEMBER;
    }
}
