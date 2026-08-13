package com.rest.server.domain.file.dto.response;

public record CollaborationTicketResponse(
        String webSocketUrl,
        String documentName,
        String token) {
}
