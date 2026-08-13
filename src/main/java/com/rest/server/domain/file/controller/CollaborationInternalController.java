package com.rest.server.domain.file.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.file.dto.request.CollaborationStateUpdateRequest;
import com.rest.server.domain.file.dto.response.CollaborationStateResponse;
import com.rest.server.domain.file.service.StudyGroupDocumentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CollaborationInternalController {

    private final StudyGroupDocumentService documentService;

    @GetMapping("/api/internal/collaboration/documents/{documentId}")
    public CollaborationStateResponse getState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long documentId) {
        return documentService.getState(secret, documentId);
    }

    @PutMapping("/api/internal/collaboration/documents/{documentId}")
    public ResponseEntity<Void> updateState(
            @RequestHeader(value = "X-Collaboration-Secret", required = false) String secret,
            @PathVariable Long documentId,
            @RequestBody @Valid CollaborationStateUpdateRequest request) {
        documentService.updateState(secret, documentId, request.state(), request.content());
        return ResponseEntity.noContent().build();
    }
}
