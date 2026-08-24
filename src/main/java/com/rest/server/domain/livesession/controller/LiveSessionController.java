package com.rest.server.domain.livesession.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.livesession.dto.request.LiveSessionVerifyRequest;
import com.rest.server.domain.livesession.dto.response.LiveSessionResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.service.LiveSessionService;
import com.rest.server.domain.livesession.service.LiveSessionService.VerifiedLiveSession;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class LiveSessionController {

    private static final String PARTICIPANT_CHIME_JOIN_ATTRIBUTE = "liveSessionChimeJoin";

    private final LiveSessionService liveSessionService;

    @GetMapping("/api/live-sessions/current")
    public LiveSessionResponse getCurrent() {
        return liveSessionService.getCurrent();
    }

    @PostMapping("/api/live-sessions/current/verify")
    public LiveSessionResponse verifyPassword(
            @RequestBody @Valid LiveSessionVerifyRequest request,
            HttpServletRequest httpRequest) {
        VerifiedLiveSession verified = liveSessionService.verifyPassword(request.password());
        httpRequest.getSession(true).setAttribute(
                LiveSessionService.PARTICIPANT_SESSION_ATTRIBUTE,
                verified.accessKey());
        return verified.response();
    }

    @GetMapping("/api/live-sessions/{sessionSlug}/access")
    public LiveSessionResponse requireAccess(
            @PathVariable String sessionSlug,
            HttpServletRequest httpRequest) {
        return liveSessionService.requireParticipantAccess(
                sessionSlug,
                getParticipantAccessKey(httpRequest));
    }

    @PostMapping("/api/live-sessions/{sessionSlug}/join")
    public ChimeJoinResponse join(
            @PathVariable String sessionSlug,
            HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession();
        ChimeJoinResponse response = liveSessionService.join(
                sessionSlug,
                (String) session.getAttribute(LiveSessionService.PARTICIPANT_SESSION_ATTRIBUTE),
                (ChimeJoinResponse) session.getAttribute(PARTICIPANT_CHIME_JOIN_ATTRIBUTE));
        session.setAttribute(PARTICIPANT_CHIME_JOIN_ATTRIBUTE, response);
        return response;
    }

    private String getParticipantAccessKey(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null
                ? null
                : (String) session.getAttribute(LiveSessionService.PARTICIPANT_SESSION_ATTRIBUTE);
    }
}
