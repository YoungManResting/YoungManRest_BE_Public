package com.rest.server.domain.studygroup.workspace.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.util.Objects;

import com.rest.server.global.entity.BaseEntity;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "study_group_workspace_folder")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupWorkspaceFolder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "folder_id")
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "parent_id")
    private StudyGroupWorkspaceFolder parent;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Builder
    private StudyGroupWorkspaceFolder(StudyGroupWorkspaceFolder parent, User user, StudyGroup studyGroup, String name) {
        this.parent = parent;
        this.user = Objects.requireNonNull(user);
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.name = Objects.requireNonNull(name);
    }

    public static StudyGroupWorkspaceFolder createRoot(User user, StudyGroup studyGroup, String name) {
        return StudyGroupWorkspaceFolder.builder()
                .user(user)
                .studyGroup(studyGroup)
                .name(name)
                .build();
    }

    public static StudyGroupWorkspaceFolder createChild(StudyGroupWorkspaceFolder parent, String name) {
        StudyGroupWorkspaceFolder requiredParent = Objects.requireNonNull(parent);
        return StudyGroupWorkspaceFolder.builder()
                .parent(requiredParent)
                .user(requiredParent.user)
                .studyGroup(requiredParent.studyGroup)
                .name(name)
                .build();
    }
}
