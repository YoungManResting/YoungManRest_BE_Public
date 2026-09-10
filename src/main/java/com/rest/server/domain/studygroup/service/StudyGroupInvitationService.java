package com.rest.server.domain.studygroup.service;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupInvitation;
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
public class StudyGroupInvitationService {

    private static final ZoneId KOREA_ZONE_ID = ZoneId.of("Asia/Seoul");

    private final StudyGroupRepository studyGroupRepository;
    private final StudyGroupMemberRepository memberRepository;
    private final StudyGroupInvitationRepository invitationRepository;
    private final StudyGroupJoinRequestRepository joinRequestRepository;
    private final UserRepository userRepository;
    private final StudyGroupMembershipService membershipService;

    @Transactional
    public void sendInvitation(Long managerUserId, Long studyGroupId, String nickname) {
        StudyGroupMember manager = membershipService.requireManager(managerUserId, studyGroupId);
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        User invitedUser = findUniqueUserByNickname(nickname);

        if (invitedUser.getId().equals(managerUserId)
                || memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, invitedUser.getId()).isPresent()) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_INVITATION);
        }
        joinRequestRepository.findByStudyGroupIdAndApplicantIdAndDeletedAtIsNull(studyGroupId, invitedUser.getId())
                .filter(request -> request.getStatus() == StudyGroupJoinRequestStatus.PENDING)
                .ifPresent(request -> {
                    throw new RestApiException(StudyGroupErrorCode.PENDING_JOIN_REQUEST_EXISTS);
                });

        StudyGroupInvitation existing = invitationRepository
                .findByStudyGroupIdAndInvitedUserIdAndDeletedAtIsNull(studyGroupId, invitedUser.getId())
                .orElse(null);
        if (existing == null) {
            invitationRepository.save(StudyGroupInvitation.create(studyGroup, invitedUser, manager.getUser()));
            return;
        }
        if (existing.getStatus() == StudyGroupInvitationStatus.PENDING) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_INVITATION);
        }
        if (existing.getStatus() == StudyGroupInvitationStatus.REJECTED
                && existing.getRespondedAt() != null
                && existing.getRespondedAt().atZone(KOREA_ZONE_ID).toLocalDate().equals(LocalDate.now(KOREA_ZONE_ID))) {
            throw new RestApiException(StudyGroupErrorCode.INVITATION_REJECTED_TODAY);
        }
        existing.resend(manager.getUser());
    }

    @Transactional(readOnly = true)
    public StudyGroupInvitationListResponse getPendingSentInvitations(Long managerUserId, Long studyGroupId) {
        membershipService.requireManager(managerUserId, studyGroupId);
        return new StudyGroupInvitationListResponse(invitationRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderBySentAtDesc(
                        studyGroupId,
                        StudyGroupInvitationStatus.PENDING)
                .stream()
                .map(StudyGroupInvitationListItem::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public StudyGroupInvitationListResponse getPendingInvitationsForUser(Long userId) {
        return new StudyGroupInvitationListResponse(invitationRepository
                .findByInvitedUserIdAndStatusAndDeletedAtIsNullOrderBySentAtDesc(
                        userId,
                        StudyGroupInvitationStatus.PENDING)
                .stream()
                .map(StudyGroupInvitationListItem::from)
                .toList());
    }

    @Transactional
    public void acceptInvitation(Long userId, Long invitationId) {
        StudyGroupInvitation invitation = findPendingInvitation(userId, invitationId);
        membershipService.addMember(invitation.getStudyGroup(), invitation.getInvitedUser());
        invitation.accept();
    }

    @Transactional
    public void rejectInvitation(Long userId, Long invitationId) {
        findPendingInvitation(userId, invitationId).reject();
    }

    private User findUniqueUserByNickname(String nickname) {
        var users = userRepository.findByNicknameAndDeletedAtIsNull(nickname);
        if (users.isEmpty()) {
            throw new RestApiException(UserErrorCode.NOT_FOUND_USER);
        }
        if (users.size() > 1) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_INVITATION);
        }
        return users.getFirst();
    }

    private StudyGroupInvitation findPendingInvitation(Long userId, Long invitationId) {
        return invitationRepository
                .findByIdAndInvitedUserIdAndStatusAndDeletedAtIsNull(
                        invitationId,
                        userId,
                        StudyGroupInvitationStatus.PENDING)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_INVITATION));
    }
}
