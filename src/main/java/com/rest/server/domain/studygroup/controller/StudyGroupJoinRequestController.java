package com.rest.server.domain.studygroup.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.studygroup.dto.response.StudyGroupJoinRequestListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupJoinRequestListResponse;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.service.StudyGroupJoinRequestService;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudyGroupJoinRequestController {

    private final StudyGroupJoinRequestService joinRequestService;

    @PostMapping("/api/study-groups/{studyGroupId}/join-requests")
    public ResponseEntity<StudyGroupJoinRequestListItem> submitJoinRequest(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        StudyGroupJoinRequestListItem joinRequest = joinRequestService
                .submitJoinRequest(requireUserId(principal), studyGroupId);
        return ResponseEntity.status(HttpStatus.CREATED).body(joinRequest);
    }

    @GetMapping("/api/users/me/study-group-join-requests")
    public StudyGroupJoinRequestListResponse getMyPendingJoinRequests(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return joinRequestService.getMyPendingJoinRequests(requireUserId(principal));
    }

    @GetMapping("/api/study-groups/{studyGroupId}/join-requests")
    public StudyGroupJoinRequestListResponse getPendingJoinRequests(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId) {
        return joinRequestService.getPendingJoinRequests(requireUserId(principal), studyGroupId);
    }

    @PostMapping("/api/study-group-join-requests/{joinRequestId}/approve")
    public ResponseEntity<Void> approveJoinRequest(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long joinRequestId) {
        joinRequestService.approveJoinRequest(requireUserId(principal), joinRequestId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/study-group-join-requests/{joinRequestId}/reject")
    public ResponseEntity<Void> rejectJoinRequest(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long joinRequestId) {
        joinRequestService.rejectJoinRequest(requireUserId(principal), joinRequestId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/study-group-join-requests/{joinRequestId}")
    public ResponseEntity<Void> cancelJoinRequest(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long joinRequestId) {
        joinRequestService.cancelJoinRequest(requireUserId(principal), joinRequestId);
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(StudyGroupErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
