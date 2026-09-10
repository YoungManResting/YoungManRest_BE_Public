package com.rest.server.domain.studygroup.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.studygroup.dto.request.StudyGroupInvitationSendRequest;
import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListResponse;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.service.StudyGroupInvitationService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudyGroupInvitationController {

    private final StudyGroupInvitationService invitationService;

    @PostMapping("/api/study-groups/{studyGroupId}/invitations")
    public ResponseEntity<Void> sendInvitation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @RequestBody @Valid StudyGroupInvitationSendRequest request) {
        invitationService.sendInvitation(requireUserId(principal), studyGroupId, request.nickname());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/study-groups/{studyGroupId}/invitations")
    public StudyGroupInvitationListResponse getPendingSentInvitations(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return invitationService.getPendingSentInvitations(requireUserId(principal), studyGroupId);
    }

    @GetMapping("/api/users/me/study-group-invitations")
    public StudyGroupInvitationListResponse getMyPendingInvitations(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return invitationService.getPendingInvitationsForUser(requireUserId(principal));
    }

    @PostMapping("/api/study-group-invitations/{invitationId}/accept")
    public ResponseEntity<Void> acceptInvitation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long invitationId) {
        invitationService.acceptInvitation(requireUserId(principal), invitationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/study-group-invitations/{invitationId}/reject")
    public ResponseEntity<Void> rejectInvitation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long invitationId) {
        invitationService.rejectInvitation(requireUserId(principal), invitationId);
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
