package com.rest.server.domain.studygroup.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.util.Objects;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFile;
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
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "comment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupComment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "file_id", nullable = false)
    private StudyGroupWorkspaceFile file;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Builder
    private StudyGroupComment(StudyGroupWorkspaceFile file, User user, String content) {
        this.file = Objects.requireNonNull(file);
        this.user = Objects.requireNonNull(user);
        this.content = Objects.requireNonNull(content);
    }

    public static StudyGroupComment create(StudyGroupWorkspaceFile file, User user, String content) {
        return StudyGroupComment.builder()
                .file(file)
                .user(user)
                .content(content)
                .build();
    }
}
