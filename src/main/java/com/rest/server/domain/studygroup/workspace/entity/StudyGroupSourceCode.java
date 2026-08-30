package com.rest.server.domain.studygroup.workspace.entity;

import java.util.Objects;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_source_code")
@DiscriminatorValue("SOURCE_CODE")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupSourceCode extends StudyGroupWorkspaceFile {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;

    @Column(name = "problem_key", nullable = false, length = 500)
    private String problemKey;

    @Column(name = "problem_title", nullable = false, length = 200)
    private String problemTitle;

    @Column(name = "language", nullable = false, length = 20)
    private String language;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "yjs_state")
    private byte[] yjsState;

    @OneToOne(mappedBy = "sourceCode", fetch = FetchType.LAZY)
    private StudyGroupSourceCodeMemo memo;

    @Builder
    private StudyGroupSourceCode(
            StudyGroupWorkspaceFolder folder,
            String name,
            StudyGroup studyGroup,
            User owner,
            String problemKey,
            String problemTitle,
            String language,
            String content) {
        super(folder, name);
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.owner = Objects.requireNonNull(owner);
        this.problemKey = Objects.requireNonNull(problemKey);
        this.problemTitle = Objects.requireNonNull(problemTitle);
        this.language = Objects.requireNonNull(language);
        this.content = Objects.requireNonNull(content);
    }

    public static StudyGroupSourceCode create(
            StudyGroupWorkspaceFolder folder,
            String name,
            StudyGroup studyGroup,
            User owner,
            String problemKey,
            String problemTitle,
            String language,
            String content) {
        return StudyGroupSourceCode.builder()
                .folder(folder)
                .name(name)
                .studyGroup(studyGroup)
                .owner(owner)
                .problemKey(problemKey)
                .problemTitle(problemTitle)
                .language(language)
                .content(content)
                .build();
    }

    public void updateLanguage(String language) {
        this.language = Objects.requireNonNull(language);
    }

    public void updateProblemTitle(String problemTitle) {
        this.problemTitle = Objects.requireNonNull(problemTitle);
    }

    public void updateContent(String content) {
        this.content = Objects.requireNonNull(content);
    }

    public void updateYjsState(byte[] yjsState) {
        this.yjsState = Objects.requireNonNull(yjsState);
    }
}
