package com.rest.server.domain.community.dto.response;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.community.entity.CommunityPost;

public record CommunityPostResponse(
        Long id,
        String boardSlug,
        String boardName,
        String title,
        String seoSlug,
        String sourceUrl,
        String authorNickname,
        boolean anonymous,
        String thumbnailUrl,
        long viewCount,
        long commentCount,
        Instant createdAt) {

    public static CommunityPostResponse from(CommunityPost post, long commentCount) {
        return new CommunityPostResponse(
                post.getId(),
                post.getBoard().getSlug(),
                post.getBoard().getName(),
                post.getTitle(),
                post.getSeoSlug(),
                post.getSourceUrl(),
                post.getAuthor().getNickname(),
                post.isAnonymous(),
                findFirstImageUrl(post.getContent()),
                post.getViewCount(),
                commentCount,
                post.getCreatedAt());
    }

    private static String findFirstImageUrl(JsonNode node) {
        if (node == null) {
            return null;
        }
        if (node.isObject() && "image".equals(node.path("type").asText())) {
            JsonNode source = node.path("attrs").get("src");
            return source != null && source.isTextual() ? source.asText() : null;
        }
        for (JsonNode child : node) {
            String imageUrl = findFirstImageUrl(child);
            if (imageUrl != null) {
                return imageUrl;
            }
        }
        return null;
    }
}
