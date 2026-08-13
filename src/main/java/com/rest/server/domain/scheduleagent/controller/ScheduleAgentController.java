package com.rest.server.domain.scheduleagent.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.scheduleagent.dto.request.ScheduleAgentMessageRequest;
import com.rest.server.domain.scheduleagent.dto.response.ScheduleAgentMessageResponse;
import com.rest.server.domain.scheduleagent.exception.ScheduleAgentErrorCode;
import com.rest.server.domain.scheduleagent.service.ScheduleAgentService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ScheduleAgentController {

    private final ScheduleAgentService scheduleAgentService;

    @PostMapping("/api/study-groups/{studyGroupId}/schedule-agent/messages")
    public ScheduleAgentMessageResponse chat(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @Valid @RequestBody ScheduleAgentMessageRequest request) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(ScheduleAgentErrorCode.UNAUTHENTICATED);
        }
        return scheduleAgentService.chat(principal.userId(), studyGroupId, request);
    }
}
