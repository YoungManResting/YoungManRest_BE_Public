package com.rest.server.domain.vibecoach.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.vibecoach.dto.request.VibeCoachMessageRequest;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachMessageResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachAudienceResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemListResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemResponse;
import com.rest.server.domain.vibecoach.service.VibeCoachProblemService;
import com.rest.server.domain.vibecoach.service.VibeCoachService;
import com.rest.server.domain.vibecoach.service.VibeCoachUsageLimitService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class VibeCoachController {

    private final VibeCoachService vibeCoachService;
    private final VibeCoachProblemService problemService;
    private final VibeCoachUsageLimitService usageLimitService;

    @GetMapping("/api/vibe-coach/audiences")
    public List<VibeCoachAudienceResponse> audiences() {
        return problemService.audiences();
    }

    @GetMapping("/api/vibe-coach/audiences/{audienceSlug}/problems")
    public VibeCoachProblemListResponse problems(@PathVariable String audienceSlug) {
        return problemService.problems(audienceSlug);
    }

    @GetMapping("/api/vibe-coach/audiences/{audienceSlug}/problems/{problemId}")
    public VibeCoachProblemResponse problem(
            @PathVariable String audienceSlug,
            @PathVariable Long problemId) {
        return problemService.problem(audienceSlug, problemId);
    }

    @PostMapping("/api/vibe-coach/messages")
    public VibeCoachMessageResponse chat(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @Valid @RequestBody VibeCoachMessageRequest request,
            HttpSession session) {
        Long userId = principal == null ? null : principal.userId();
        usageLimitService.reserve(userId, session.getId());
        return vibeCoachService.chat(userId, request);
    }
}
