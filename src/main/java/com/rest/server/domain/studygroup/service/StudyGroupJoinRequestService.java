package com.rest.server.domain.studygroup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.dto.response.StudyGroupJoinRequestListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupJoinRequestListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupJoinRequest;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupInvitationStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupJoinRequestStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupInvitationRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupJoinRequestRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupJoinRequestService {

    private final StudyGroupRepository studyGroupRepository;
    private final StudyGroupMemberRepository memberRepository;
    private final StudyGroupJoinRequestRepository joinRequestRepository;
    private final StudyGroupInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final StudyGroupMembershipService membershipService;

    @Transactional
    public StudyGroupJoinRequestListItem submitJoinRequest(Long userId, Long studyGroupId) {
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        if (studyGroup.isPrivate()) {
            throw new RestApiException(StudyGroupErrorCode.CANNOT_JOIN_PRIVATE_STUDY_GROUP);
        }
        if (memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId).isPresent()) {
            throw new RestApiException(StudyGroupErrorCode.ALREADY_STUDY_GROUP_MEMBER);
        }
        invitationRepository.findByStudyGroupIdAndInvitedUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .filter(invitation -> invitation.getStatus() == StudyGroupInvitationStatus.PENDING)
                .ifPresent(invitation -> {
                    throw new RestApiException(StudyGroupErrorCode.PENDING_INVITATION_EXISTS);
                });

        StudyGroupJoinRequest existing = joinRequestRepository
                .findByStudyGroupIdAndApplicantIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElse(null);
        if (existing != null) {
            if (existing.getStatus() == StudyGroupJoinRequestStatus.PENDING) {
                throw new RestApiException(StudyGroupErrorCode.JOIN_REQUEST_ALREADY_PENDING);
            }
            existing.resubmit();
            return StudyGroupJoinRequestListItem.from(existing);
        }

        User applicant = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
        StudyGroupJoinRequest joinRequest = joinRequestRepository.save(
                StudyGroupJoinRequest.create(studyGroup, applicant));
        return StudyGroupJoinRequestListItem.from(joinRequest);
    }

    @Transactional(readOnly = true)
    public StudyGroupJoinRequestListResponse getMyPendingJoinRequests(Long userId) {
        return new StudyGroupJoinRequestListResponse(joinRequestRepository
                .findByApplicantIdAndStatusAndDeletedAtIsNullOrderByRequestedAtDesc(
                        userId,
                        StudyGroupJoinRequestStatus.PENDING)
                .stream()
                .map(StudyGroupJoinRequestListItem::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public StudyGroupJoinRequestListResponse getPendingJoinRequests(Long managerUserId, Long studyGroupId) {
        membershipService.requireManager(managerUserId, studyGroupId);
        return new StudyGroupJoinRequestListResponse(joinRequestRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByRequestedAtDesc(
                        studyGroupId,
                        StudyGroupJoinRequestStatus.PENDING)
                .stream()
                .map(StudyGroupJoinRequestListItem::from)
                .toList());
    }

    @Transactional
    public void approveJoinRequest(Long managerUserId, Long joinRequestId) {
        StudyGroupJoinRequest joinRequest = findPendingJoinRequest(joinRequestId);
        StudyGroupMember manager = membershipService.requireManager(
                managerUserId,
                joinRequest.getStudyGroup().getId());
        membershipService.addMember(joinRequest.getStudyGroup(), joinRequest.getApplicant());
        joinRequest.approve(manager.getUser());
    }

    @Transactional
    public void rejectJoinRequest(Long managerUserId, Long joinRequestId) {
        StudyGroupJoinRequest joinRequest = findPendingJoinRequest(joinRequestId);
        StudyGroupMember manager = membershipService.requireManager(
                managerUserId,
                joinRequest.getStudyGroup().getId());
        joinRequest.reject(manager.getUser());
    }

    @Transactional
    public void cancelJoinRequest(Long userId, Long joinRequestId) {
        joinRequestRepository
                .findByIdAndApplicantIdAndStatusAndDeletedAtIsNull(
                        joinRequestId,
                        userId,
                        StudyGroupJoinRequestStatus.PENDING)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_JOIN_REQUEST))
                .cancel();
    }

    private StudyGroupJoinRequest findPendingJoinRequest(Long joinRequestId) {
        return joinRequestRepository
                .findByIdAndStatusAndDeletedAtIsNull(joinRequestId, StudyGroupJoinRequestStatus.PENDING)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_JOIN_REQUEST));
    }
}
