package com.rest.server.domain.livesession.dto.response;

import com.rest.server.domain.livesession.entity.LiveSession;

public record LiveSessionResponse(
        String sessionName,
        String presenterName,
        String sessionSlug) {

    public static LiveSessionResponse from(LiveSession liveSession) {
        return new LiveSessionResponse(
                liveSession.getSessionName(),
                liveSession.getPresenterName(),
                liveSession.getSlug());
    }
}
