package com.rest.server.domain.studygroup.workspace.dto.response;

public record CollaborationTicketResponse(
        String webSocketUrl,
        String documentName,
        String token) {
}
