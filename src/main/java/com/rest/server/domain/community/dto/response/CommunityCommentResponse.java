package com.rest.server.domain.community.dto.response;

import java.time.Instant;

import com.rest.server.domain.community.entity.CommunityComment;

public record CommunityCommentResponse(
        Long id,
        Long authorId,
        String authorNickname,
        String content,
        Long parentCommentId,
        Instant createdAt) {

    public static CommunityCommentResponse from(CommunityComment comment) {
        return new CommunityCommentResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getNickname(),
                comment.getContent(),
                comment.getParent() == null ? null : comment.getParent().getId(),
                comment.getCreatedAt());
    }
}
