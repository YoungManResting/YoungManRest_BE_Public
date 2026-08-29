package com.rest.server.domain.community.dto.response;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.community.entity.CommunityPost;

public record CommunityPostDetailResponse(
        Long id,
        String boardSlug,
        String boardName,
        String title,
        String authorNickname,
        boolean anonymous,
        JsonNode content,
        String thumbnailUrl,
        long viewCount,
        Instant createdAt) {

    public static CommunityPostDetailResponse from(CommunityPost post) {
        CommunityPostResponse summary = CommunityPostResponse.from(post);
        return new CommunityPostDetailResponse(
                summary.id(),
                summary.boardSlug(),
                summary.boardName(),
                summary.title(),
                summary.authorNickname(),
                summary.anonymous(),
                post.getContent(),
                summary.thumbnailUrl(),
                summary.viewCount(),
                summary.createdAt());
    }
}
