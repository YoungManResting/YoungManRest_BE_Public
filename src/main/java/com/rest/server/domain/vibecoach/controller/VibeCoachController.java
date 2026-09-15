package com.rest.server.domain.vibecoach.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.vibecoach.dto.request.VibeCoachMessageRequest;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachMessageResponse;
import com.rest.server.domain.vibecoach.service.VibeCoachService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class VibeCoachController {

    private final VibeCoachService vibeCoachService;

    @PostMapping("/api/vibe-coach/messages")
    public VibeCoachMessageResponse chat(@Valid @RequestBody VibeCoachMessageRequest request) {
        return vibeCoachService.chat(request);
    }
}
