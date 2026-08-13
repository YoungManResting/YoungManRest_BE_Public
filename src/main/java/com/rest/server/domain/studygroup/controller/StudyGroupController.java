package com.rest.server.domain.studygroup.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.studygroup.dto.request.StudyGroupCreateRequest;
import com.rest.server.domain.studygroup.dto.request.StudyGroupInvitationCreateRequest;
import com.rest.server.domain.studygroup.dto.request.StudyGroupOwnerTransferRequest;
import com.rest.server.domain.studygroup.dto.request.StudyGroupUpdateRequest;
import com.rest.server.domain.studygroup.dto.response.StudyGroupCreateResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupMemberListResponse;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.service.StudyGroupService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class StudyGroupController {

    private final StudyGroupService studyGroupService;

    @GetMapping("/api/study-groups")
    public StudyGroupListResponse getStudyGroups(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestParam(required = false) Long cursor,
            @RequestParam @Min(1) @Max(100) int size) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }

        return studyGroupService.getStudyGroups(principal.userId(), cursor, size);
    }

    @PostMapping("/api/study-groups")
    public ResponseEntity<StudyGroupCreateResponse> create(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid StudyGroupCreateRequest request) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }

        Long studyGroupId = studyGroupService.createStudyGroup(
                principal.userId(),
                request.name(),
                request.description());
        return ResponseEntity.status(201).body(new StudyGroupCreateResponse(studyGroupId));
    }

    @PostMapping("/api/study-groups/{studyGroupId}/invitations")
    public ResponseEntity<Void> invite(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @RequestBody @Valid StudyGroupInvitationCreateRequest request) {
        Long userId = requireUserId(principal);
        studyGroupService.inviteMember(userId, studyGroupId, request.nickname());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/study-groups/{studyGroupId}/invitations")
    public StudyGroupInvitationListResponse getSentInvitations(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return studyGroupService.getSentInvitations(requireUserId(principal), studyGroupId);
    }

    @GetMapping("/api/study-groups/{studyGroupId}/members")
    public StudyGroupMemberListResponse getMembers(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return studyGroupService.getStudyGroupMembers(requireUserId(principal), studyGroupId);
    }

    @GetMapping("/api/study-group-invitations")
    public StudyGroupInvitationListResponse getReceivedInvitations(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return studyGroupService.getReceivedInvitations(requireUserId(principal));
    }

    @PostMapping("/api/study-group-invitations/{invitationId}/accept")
    public ResponseEntity<Void> acceptInvitation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long invitationId) {
        studyGroupService.acceptInvitation(requireUserId(principal), invitationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/study-group-invitations/{invitationId}/reject")
    public ResponseEntity<Void> rejectInvitation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long invitationId) {
        studyGroupService.rejectInvitation(requireUserId(principal), invitationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/study-groups/{studyGroupId}")
    public ResponseEntity<Void> update(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @RequestBody @Valid StudyGroupUpdateRequest request) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }

        studyGroupService.updateStudyGroupName(principal.userId(), studyGroupId, request.studyGroupName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/study-groups/{studyGroupId}/owner")
    public ResponseEntity<Void> transferOwnership(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @RequestBody @Valid StudyGroupOwnerTransferRequest request) {
        studyGroupService.transferStudyGroupOwnership(
                requireUserId(principal),
                studyGroupId,
                request.userId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/study-groups/{studyGroupId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }

        studyGroupService.deleteStudyGroup(principal.userId(), studyGroupId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/study-groups/{studyGroupId}/members/me")
    public ResponseEntity<Void> leave(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        studyGroupService.leaveStudyGroup(requireUserId(principal), studyGroupId);
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
