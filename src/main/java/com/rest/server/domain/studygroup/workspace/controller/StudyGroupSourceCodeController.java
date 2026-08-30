package com.rest.server.domain.studygroup.workspace.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeCompletionUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeLanguageUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeMemoUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeSyncRequest;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeMemoResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeListResponse;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupSourceCodeService;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudyGroupSourceCodeController {

    private final StudyGroupSourceCodeService sourceCodeService;

    @GetMapping("/api/study-groups/{studyGroupId}/source-codes")
    public StudyGroupSourceCodeListResponse getSourceCodes(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return sourceCodeService.getSourceCodes(requireUserId(principal), studyGroupId);
    }

    @PostMapping("/api/study-groups/{studyGroupId}/source-codes/sync")
    public StudyGroupSourceCodeListResponse syncSourceCodes(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @RequestBody @Valid SourceCodeSyncRequest request) {
        return sourceCodeService.syncSourceCodes(requireUserId(principal), studyGroupId, request.problems());
    }

    @PatchMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}")
    public ResponseEntity<Void> updateLanguage(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid SourceCodeLanguageUpdateRequest request) {
        sourceCodeService.updateLanguage(
                requireUserId(principal), studyGroupId, sourceCodeId, request.language());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/completion")
    public ResponseEntity<Void> updateCompletion(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid SourceCodeCompletionUpdateRequest request) {
        sourceCodeService.updateCompletion(
                requireUserId(principal), studyGroupId, sourceCodeId, request.completed());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/memo")
    public SourceCodeMemoResponse getMemo(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId) {
        return sourceCodeService.getMemo(requireUserId(principal), studyGroupId, sourceCodeId);
    }

    @PutMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/memo")
    public SourceCodeMemoResponse updateMemo(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid SourceCodeMemoUpdateRequest request) {
        return sourceCodeService.updateMemo(
                requireUserId(principal), studyGroupId, sourceCodeId, request);
    }

    @PostMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/collaboration-ticket")
    public CollaborationTicketResponse createTicket(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId) {
        return sourceCodeService.createTicket(requireUserId(principal), studyGroupId, sourceCodeId);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
