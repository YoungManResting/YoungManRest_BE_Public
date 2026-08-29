package com.rest.server.domain.community.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CommunityImagePresignRequest(
        @NotBlank @Size(max = 100) String contentType,
        @Positive long fileSize) {
}
