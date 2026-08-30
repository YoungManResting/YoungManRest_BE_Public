package com.rest.server.domain.studygroup.workspace.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.util.Objects;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_workspace_file")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "file_kind", length = 20)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class StudyGroupWorkspaceFile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "folder_id", nullable = false)
    private StudyGroupWorkspaceFolder folder;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    protected StudyGroupWorkspaceFile(StudyGroupWorkspaceFolder folder, String name) {
        this.folder = Objects.requireNonNull(folder);
        this.name = Objects.requireNonNull(name);
    }
}
