package com.rest.server.domain.file.dto.response;

public record CollaborationStateResponse(
        String state,
        String name,
        String content) {
}
