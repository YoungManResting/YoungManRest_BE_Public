package com.rest.server.domain.studygroup.workspace.dto.response;

import java.time.Instant;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment;

public record SourceCodeCommentResponse(
        Long id,
        Long authorId,
        String authorNickname,
        String content,
        Instant createdAt,
        Instant updatedAt) {

    public static SourceCodeCommentResponse from(StudyGroupSourceCodeComment comment) {
        return new SourceCodeCommentResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getNickname(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt());
    }
}
