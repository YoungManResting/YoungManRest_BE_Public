package com.rest.server.domain.studygroup.workspace.entity;

import java.util.Objects;

import org.hibernate.annotations.DynamicUpdate;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_workspace_document")
@DiscriminatorValue("DOCUMENT")
@DynamicUpdate
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupDocument extends StudyGroupWorkspaceFile {

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "yjs_state")
    private byte[] yjsState;

    @Builder
    private StudyGroupDocument(StudyGroupWorkspaceFolder folder, String name, String content) {
        super(folder, name);
        this.content = Objects.requireNonNull(content);
    }

    public static StudyGroupDocument create(StudyGroupWorkspaceFolder folder, String name, String content) {
        return StudyGroupDocument.builder()
                .folder(folder)
                .name(name)
                .content(content)
                .build();
    }

    public void updateContent(String content) {
        this.content = Objects.requireNonNull(content);
    }

    public void updateYjsState(byte[] yjsState) {
        this.yjsState = Objects.requireNonNull(yjsState);
    }
}
