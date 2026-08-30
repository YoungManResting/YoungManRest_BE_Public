package com.rest.server.domain.studygroup.workspace.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.studygroup.workspace.dto.request.CollaborationStateUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationStateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationDocumentUpdateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeCommentResponse;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupDocumentService;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupSourceCodeCommentService;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupSourceCodeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CollaborationInternalController {

    private final StudyGroupDocumentService documentService;
    private final StudyGroupSourceCodeService sourceCodeService;
    private final StudyGroupSourceCodeCommentService sourceCodeCommentService;

    @GetMapping("/api/internal/collaboration/documents/{documentId}")
    public CollaborationStateResponse getState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long documentId) {
        return documentService.getState(secret, documentId);
    }

    @PutMapping("/api/internal/collaboration/documents/{documentId}")
    public CollaborationDocumentUpdateResponse updateState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long documentId,
            @RequestBody @Valid CollaborationStateUpdateRequest request) {
        return documentService.updateState(secret, documentId, request.state(), request.content());
    }

    @GetMapping("/api/internal/collaboration/source-codes/{sourceCodeId}")
    public CollaborationStateResponse getSourceCodeState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long sourceCodeId) {
        return sourceCodeService.getState(secret, sourceCodeId);
    }

    @PutMapping("/api/internal/collaboration/source-codes/{sourceCodeId}")
    public ResponseEntity<Void> updateSourceCodeState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid CollaborationStateUpdateRequest request) {
        sourceCodeService.updateState(secret, sourceCodeId, request.state(), request.content());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/internal/collaboration/source-codes/{sourceCodeId}/comments/{commentId}")
    public SourceCodeCommentResponse getCommentForBroadcast(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long sourceCodeId,
            @PathVariable Long commentId,
            @RequestHeader("X-Collaboration-User-Id") Long authorId) {
        return sourceCodeCommentService.getCommentForBroadcast(secret, sourceCodeId, commentId, authorId);
    }
}
