package com.rest.server.domain.folder.entity;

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
@Table(name = "folder")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Folder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "folder_id")
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "parent_id")
    private Folder parent;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Builder
    private Folder(Folder parent, User user, StudyGroup studyGroup, String name) {
        this.parent = parent;
        this.user = Objects.requireNonNull(user);
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.name = Objects.requireNonNull(name);
    }

    public static Folder createRoot(User user, StudyGroup studyGroup, String name) {
        return Folder.builder()
                .user(user)
                .studyGroup(studyGroup)
                .name(name)
                .build();
    }

    public static Folder createChild(Folder parent, String name) {
        Folder requiredParent = Objects.requireNonNull(parent);
        return Folder.builder()
                .parent(requiredParent)
                .user(requiredParent.user)
                .studyGroup(requiredParent.studyGroup)
                .name(name)
                .build();
    }
}
