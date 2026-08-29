package com.rest.server.domain.community.dto.request;

import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommunityPostCreateRequest(
        @NotNull Long boardId,
        @NotBlank @Size(max = 200) String title,
        @NotNull JsonNode content,
        @Size(max = 10) List<@NotNull Long> attachmentIds) {
}
