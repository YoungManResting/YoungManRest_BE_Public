package com.rest.server.domain.studygroup.workspace.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.util.Objects;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_source_code_comment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupSourceCodeComment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "file_id", nullable = false)
    private StudyGroupSourceCode sourceCode;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User author;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    private StudyGroupSourceCodeComment(StudyGroupSourceCode sourceCode, User author, String content) {
        this.sourceCode = Objects.requireNonNull(sourceCode);
        this.author = Objects.requireNonNull(author);
        this.content = Objects.requireNonNull(content);
    }

    public static StudyGroupSourceCodeComment create(
            StudyGroupSourceCode sourceCode, User author, String content) {
        return new StudyGroupSourceCodeComment(sourceCode, author, content);
    }

    public void updateContent(String content) {
        this.content = Objects.requireNonNull(content);
    }
}
