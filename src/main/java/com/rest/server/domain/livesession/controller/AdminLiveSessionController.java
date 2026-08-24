package com.rest.server.domain.livesession.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.livesession.dto.request.LiveSessionStartRequest;
import com.rest.server.domain.livesession.dto.response.LiveSessionStartResponse;
import com.rest.server.domain.livesession.exception.LiveSessionErrorCode;
import com.rest.server.domain.livesession.service.LiveSessionService;
import com.rest.server.domain.livesession.service.OpenAiRealtimeTranscriptionService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminLiveSessionController {

    private final LiveSessionService liveSessionService;
    private final OpenAiRealtimeTranscriptionService transcriptionService;

    @PostMapping("/api/admin/live-sessions/start")
    public LiveSessionStartResponse start(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid LiveSessionStartRequest request) {
        return liveSessionService.start(requireUserId(principal), request);
    }

    @PostMapping(
            value = "/api/admin/live-sessions/{sessionSlug}/transcription-session",
            consumes = "application/sdp",
            produces = "application/sdp")
    public ResponseEntity<String> createTranscriptionSession(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable String sessionSlug,
            @RequestBody String sdp) {
        liveSessionService.requireAdminSession(requireUserId(principal), sessionSlug);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("application/sdp"))
                .body(transcriptionService.createSession(sdp));
    }

    @PostMapping("/api/admin/live-sessions/stop")
    public ResponseEntity<Void> stop(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        liveSessionService.stop(requireUserId(principal));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/live-sessions/{sessionSlug}/resume")
    public LiveSessionStartResponse resume(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable String sessionSlug) {
        return liveSessionService.resume(requireUserId(principal), sessionSlug);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(LiveSessionErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
