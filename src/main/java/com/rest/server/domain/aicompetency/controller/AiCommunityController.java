package com.rest.server.domain.aicompetency.controller;

import java.time.Duration;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.aicompetency.service.*;
import com.rest.server.domain.aicompetency.dto.request.*;
import com.rest.server.domain.aicompetency.dto.response.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AiCommunityController {
    private final AiCommunityIdentityService identities;
    private final AiCommunityService community;
    @Value("${server.servlet.session.cookie.secure}")
    private boolean secureCookie;

    @GetMapping("/api/ai-competency/community")
    public AiCommunitySnapshot snapshot(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @CookieValue(name = "AI_GUEST", required = false) String guest, HttpServletResponse response) {
        return community.snapshot(identity(principal, guest, response));
    }

    @PostMapping("/api/ai-competency/chat/messages")
    public ChatMessageResponse sendMessage(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @CookieValue(name = "AI_GUEST", required = false) String guest,
            @Valid @RequestBody ChatMessageRequest request, HttpServletResponse response) {
        return community.sendMessage(identity(principal, guest, response), request);
    }

    @PostMapping("/api/ai-competency/games/{gameSlug}/clear-events")
    public ClearEventResponse clearGame(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @CookieValue(name = "AI_GUEST", required = false) String guest,
            @PathVariable String gameSlug, @Valid @RequestBody ClearEventRequest request,
            HttpServletResponse response) {
        return community.clearGame(identity(principal, guest, response), gameSlug, request);
    }

    private AiCommunityIdentityService.Identity identity(
            ApplicationUserPrincipal principal, String guest, HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        var identity = identities.resolve(principal == null ? null : principal.userId(), guest);
        if (identity.newGuestToken() != null) {
            response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("AI_GUEST", identity.newGuestToken())
                    .httpOnly(true).secure(secureCookie).sameSite("Lax").path("/")
                    .maxAge(Duration.ofDays(365)).build().toString());
        }
        return identity;
    }
}

