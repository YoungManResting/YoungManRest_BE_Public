package com.rest.server.domain.file.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.file.dto.request.DocumentContentUpdateRequest;
import com.rest.server.domain.file.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.file.dto.response.StudyGroupDocumentListResponse;
import com.rest.server.domain.file.service.StudyGroupDocumentService;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudyGroupDocumentController {

    private final StudyGroupDocumentService documentService;

    @GetMapping("/api/study-groups/{studyGroupId}/documents")
    public StudyGroupDocumentListResponse getDocuments(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return documentService.getDocuments(requireUserId(principal), studyGroupId);
    }

    @PatchMapping("/api/study-groups/{studyGroupId}/documents/{documentId}")
    public ResponseEntity<Void> updateContent(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long documentId,
            @RequestBody @Valid DocumentContentUpdateRequest request) {
        documentService.updateContent(requireUserId(principal), studyGroupId, documentId, request.content());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/study-groups/{studyGroupId}/documents/{documentId}/collaboration-ticket")
    public CollaborationTicketResponse createTicket(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long documentId) {
        return documentService.createTicket(requireUserId(principal), studyGroupId, documentId);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
