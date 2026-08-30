package com.rest.server.domain.studygroup.workspace.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeCommentCreateRequest;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeCommentUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeCommentListResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeCommentResponse;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupSourceCodeCommentService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudyGroupSourceCodeCommentController {

    private final StudyGroupSourceCodeCommentService commentService;

    @GetMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/comments")
    public SourceCodeCommentListResponse getComments(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId) {
        return commentService.getComments(requireUserId(principal), studyGroupId, sourceCodeId);
    }

    @PostMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/comments")
    public ResponseEntity<SourceCodeCommentResponse> createComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid SourceCodeCommentCreateRequest request) {
        return ResponseEntity.status(201).body(commentService.createComment(
                requireUserId(principal), studyGroupId, sourceCodeId, request.content()));
    }

    @PatchMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/comments/{commentId}")
    public SourceCodeCommentResponse updateComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @PathVariable Long commentId,
            @RequestBody @Valid SourceCodeCommentUpdateRequest request) {
        return commentService.updateComment(
                requireUserId(principal), studyGroupId, sourceCodeId, commentId, request.content());
    }

    @DeleteMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @PathVariable Long commentId) {
        commentService.deleteComment(requireUserId(principal), studyGroupId, sourceCodeId, commentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/comment-collaboration-ticket")
    public CollaborationTicketResponse createTicket(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId) {
        return commentService.createTicket(requireUserId(principal), studyGroupId, sourceCodeId);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
