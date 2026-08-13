package com.rest.server.domain.codeexecution.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.dto.response.CodeExecutionResponse;
import com.rest.server.domain.codeexecution.exception.CodeExecutionErrorCode;
import com.rest.server.domain.codeexecution.service.CodeExecutionService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequiredArgsConstructor
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;

    @PostMapping("/api/study-groups/{studyGroupId}/code-executions")
    public CodeExecutionResponse execute(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @Valid @RequestBody CodeExecutionRequest request) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(CodeExecutionErrorCode.UNAUTHENTICATED);
        }
        return codeExecutionService.execute(principal.userId(), studyGroupId, request);
    }
}
