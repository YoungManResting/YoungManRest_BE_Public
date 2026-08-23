package com.rest.server.domain.livesession.dto.response;

public record LiveSessionStartResponse(
        String sessionName,
        String presenterName,
        String sessionSlug,
        ChimeJoinResponse chime) {

    public static LiveSessionStartResponse from(
            LiveSessionResponse session,
            ChimeJoinResponse chime) {
        return new LiveSessionStartResponse(
                session.sessionName(),
                session.presenterName(),
                session.sessionSlug(),
                chime);
    }
}
