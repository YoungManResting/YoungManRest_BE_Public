package com.rest.server.domain.portfolio.dto.response;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.portfolio.entity.Portfolio;

public record PortfolioResponse(
        Long userId,
        String nickname,
        String title,
        JsonNode content,
        boolean published,
        Instant updatedAt) {

    public static PortfolioResponse from(Portfolio portfolio) {
        return new PortfolioResponse(
                portfolio.getUser().getId(),
                portfolio.getUser().getNickname(),
                portfolio.getTitle(),
                portfolio.getContent(),
                portfolio.isPublished(),
                portfolio.getUpdatedAt());
    }
}
