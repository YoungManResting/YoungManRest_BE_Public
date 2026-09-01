package com.rest.server.domain.community.dto.response;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.community.entity.CommunityPost;

public record CommunityPostDetailResponse(
        Long id,
        String boardSlug,
        String boardName,
        String title,
        String seoSlug,
        String sourceUrl,
        String authorNickname,
        boolean anonymous,
        JsonNode content,
        String thumbnailUrl,
        long viewCount,
        Instant createdAt,
        List<String> primaryKeywords,
        String metaDescription,
        JsonNode faqs,
        String aiSummary) {

    public static CommunityPostDetailResponse from(CommunityPost post, long commentCount) {
        CommunityPostResponse summary = CommunityPostResponse.from(post, commentCount);
        return new CommunityPostDetailResponse(
                summary.id(),
                summary.boardSlug(),
                summary.boardName(),
                summary.title(),
                summary.seoSlug(),
                summary.sourceUrl(),
                summary.authorNickname(),
                summary.anonymous(),
                post.getContent(),
                summary.thumbnailUrl(),
                summary.viewCount(),
                summary.createdAt(),
                summary.primaryKeywords(),
                post.getMetaDescription(),
                post.getFaqs(),
                post.getAiSummary());
    }
}
