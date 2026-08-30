package com.rest.server.domain.studygroup.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupInvitationListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupMemberListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupMemberListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupDocumentService;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupWorkspaceFolderRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupService {

    private final UserRepository userRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupWorkspaceFolderRepository folderRepository;
    private final StudyGroupDocumentRepository documentRepository;
    private final StudyGroupDocumentService documentService;

    @Transactional(readOnly = true)
    public StudyGroupListResponse getStudyGroups(Long userId, Long cursor, int size) {
        List<StudyGroup> results = studyGroupRepository.findJoinedStudyGroups(
                userId,
                StudyGroupMemberStatus.ACTIVE,
                cursor,
                PageRequest.of(0, size + 1));
        boolean hasNext = results.size() > size;
        List<StudyGroupListItem> studyGroups = results.stream()
                .limit(size)
                .map(studyGroup -> StudyGroupListItem.from(
                        studyGroup,
                        studyGroupMemberRepository.countByStudyGroupIdAndStatusAndDeletedAtIsNull(
                                studyGroup.getId(),
                                StudyGroupMemberStatus.ACTIVE),
                        studyGroupMemberRepository
                                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroup.getId(), userId)
                                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN))
                                .getRole()))
                .toList();
        Long nextCursor = hasNext ? studyGroups.getLast().studyGroupId() : null;

        return new StudyGroupListResponse(studyGroups, nextCursor, hasNext);
    }

    @Transactional
    public Long createStudyGroup(Long userId, String name, String description) {
    	User owner = userRepository.findById(userId)
    			.orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
        StudyGroup studyGroup = studyGroupRepository.save(StudyGroup.create(name, description));
        StudyGroupMember ownerMembership = StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        studyGroupMemberRepository.save(ownerMembership);
        StudyGroupWorkspaceFolder rootFolder = folderRepository.save(StudyGroupWorkspaceFolder.createRoot(owner, studyGroup, name));
        documentRepository.save(StudyGroupDocument.create(rootFolder, "README.md", "# " + name + "\n"));
        documentRepository.save(StudyGroupDocument.create(rootFolder, "일정.md", "# 일정\n"));
        return studyGroup.getId();
    }

    @Transactional
    public void inviteMember(Long userId, Long studyGroupId, String nickname) {
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        StudyGroupMember requester = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (requester.getStatus() != StudyGroupMemberStatus.ACTIVE
                || (requester.getRole() != StudyGroupRole.OWNER && requester.getRole() != StudyGroupRole.ADMIN)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        List<User> users = userRepository.findByNicknameAndDeletedAtIsNull(nickname);
        if (users.isEmpty()) {
            throw new RestApiException(UserErrorCode.NOT_FOUND_USER);
        }
        if (users.size() > 1) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_INVITATION);
        }
        User invitedUser = users.getFirst();
        if (invitedUser.getId().equals(userId)
                || studyGroupMemberRepository
                        .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, invitedUser.getId())
                        .isPresent()) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_INVITATION);
        }

        studyGroupMemberRepository.save(StudyGroupMember.create(
                invitedUser,
                studyGroup,
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.PENDING,
                null,
                null,
                null));
    }

    @Transactional(readOnly = true)
    public StudyGroupInvitationListResponse getSentInvitations(Long userId, Long studyGroupId) {
        assertCanManageStudyGroup(userId, studyGroupId);
        return new StudyGroupInvitationListResponse(studyGroupMemberRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        studyGroupId,
                        StudyGroupMemberStatus.PENDING)
                .stream()
                .map(StudyGroupInvitationListItem::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public StudyGroupInvitationListResponse getReceivedInvitations(Long userId) {
        return new StudyGroupInvitationListResponse(studyGroupMemberRepository
                .findReceivedInvitations(userId, StudyGroupMemberStatus.PENDING)
                .stream()
                .map(StudyGroupInvitationListItem::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public StudyGroupMemberListResponse getStudyGroupMembers(Long userId, Long studyGroupId) {
        StudyGroupMember requester = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (requester.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        return new StudyGroupMemberListResponse(studyGroupMemberRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                        studyGroupId,
                        StudyGroupMemberStatus.ACTIVE)
                .stream()
                .map(StudyGroupMemberListItem::from)
                .toList());
    }

    @Transactional
    public void acceptInvitation(Long userId, Long invitationId) {
        StudyGroupMember invitation = findPendingInvitation(userId, invitationId);
        invitation.accept();
        documentService.reconcileScheduleForStudyGroup(invitation.getStudyGroup().getId());
    }

    @Transactional
    public void rejectInvitation(Long userId, Long invitationId) {
        findPendingInvitation(userId, invitationId).reject();
    }

    @Transactional
    public void updateStudyGroupName(Long userId, Long studyGroupId, String name) {
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        StudyGroupMember member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));

        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE
                || (member.getRole() != StudyGroupRole.OWNER && member.getRole() != StudyGroupRole.ADMIN)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        studyGroup.updateName(name);
    }

    @Transactional
    public void deleteStudyGroup(Long userId, Long studyGroupId) {
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        StudyGroupMember member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));

        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE || member.getRole() != StudyGroupRole.OWNER) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        studyGroup.getStudyGroupMembers().forEach(StudyGroupMember::delete);
        studyGroup.delete();
    }

    @Transactional
    public void leaveStudyGroup(Long userId, Long studyGroupId) {
        StudyGroupMember member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));

        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        if (member.getRole() == StudyGroupRole.OWNER) {
            StudyGroupMember nextOwner = studyGroupMemberRepository
                    .findFirstByStudyGroupIdAndStatusAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(
                            studyGroupId,
                            StudyGroupMemberStatus.ACTIVE,
                            userId)
                    .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.CANNOT_LEAVE_STUDY_GROUP));
            nextOwner.becomeOwner();
        }

        member.delete();
    }

    @Transactional
    public void transferStudyGroupOwnership(Long userId, Long studyGroupId, Long nextOwnerUserId) {
        StudyGroupMember owner = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (owner.getStatus() != StudyGroupMemberStatus.ACTIVE || owner.getRole() != StudyGroupRole.OWNER) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        StudyGroupMember nextOwner = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, nextOwnerUserId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.INVALID_OWNER_TRANSFER));
        if (nextOwner.getStatus() != StudyGroupMemberStatus.ACTIVE || nextOwnerUserId.equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_OWNER_TRANSFER);
        }

        owner.becomeMember();
        nextOwner.becomeOwner();
    }

    private void assertCanManageStudyGroup(Long userId, Long studyGroupId) {
        StudyGroupMember member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE
                || (member.getRole() != StudyGroupRole.OWNER && member.getRole() != StudyGroupRole.ADMIN)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

    private StudyGroupMember findPendingInvitation(Long userId, Long invitationId) {
        return studyGroupMemberRepository
                .findByIdAndUserIdAndStatusAndDeletedAtIsNull(
                        invitationId,
                        userId,
                        StudyGroupMemberStatus.PENDING)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_INVITATION));
    }
}
