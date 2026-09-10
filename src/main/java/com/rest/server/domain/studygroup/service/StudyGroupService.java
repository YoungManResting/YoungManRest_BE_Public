package com.rest.server.domain.studygroup.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.dto.response.PublicStudyGroupListItem;
import com.rest.server.domain.studygroup.dto.response.PublicStudyGroupListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.dto.response.StudyGroupMemberListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupMemberListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupInvitation;
import com.rest.server.domain.studygroup.entity.StudyGroupJoinRequest;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupInvitationRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupJoinRequestRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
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
    private final StudyGroupMemberRepository memberRepository;
    private final StudyGroupInvitationRepository invitationRepository;
    private final StudyGroupJoinRequestRepository joinRequestRepository;
    private final StudyGroupWorkspaceFolderRepository folderRepository;
    private final StudyGroupDocumentRepository documentRepository;

    @Transactional(readOnly = true)
    public StudyGroupListResponse getStudyGroups(Long userId, Long cursor, int size) {
        List<StudyGroup> results = studyGroupRepository.findJoinedStudyGroups(
                userId,
                cursor,
                PageRequest.of(0, size + 1));
        boolean hasNext = results.size() > size;
        List<StudyGroupListItem> studyGroups = results.stream()
                .limit(size)
                .map(studyGroup -> StudyGroupListItem.from(
                        studyGroup,
                        memberRepository.countByStudyGroupIdAndDeletedAtIsNull(studyGroup.getId()),
                        requireMember(userId, studyGroup.getId()).getRole()))
                .toList();
        Long nextCursor = hasNext ? studyGroups.getLast().studyGroupId() : null;
        return new StudyGroupListResponse(studyGroups, nextCursor, hasNext);
    }

    @Transactional(readOnly = true)
    public PublicStudyGroupListResponse getPublicStudyGroups(Long userId, Long cursor, int size) {
        List<StudyGroup> results = studyGroupRepository.findPublicStudyGroups(
                userId,
                cursor,
                PageRequest.of(0, size + 1));
        boolean hasNext = results.size() > size;
        List<PublicStudyGroupListItem> studyGroups = results.stream()
                .limit(size)
                .map(studyGroup -> PublicStudyGroupListItem.from(
                        studyGroup,
                        memberRepository.countByStudyGroupIdAndDeletedAtIsNull(studyGroup.getId())))
                .toList();
        Long nextCursor = hasNext ? studyGroups.getLast().studyGroupId() : null;
        return new PublicStudyGroupListResponse(studyGroups, nextCursor, hasNext);
    }

    @Transactional
    public Long createStudyGroup(Long userId, String name, String description, boolean isPrivate) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
        StudyGroup studyGroup = StudyGroup.create(name, description);
        studyGroup.updatePrivate(isPrivate);
        studyGroup = studyGroupRepository.save(studyGroup);
        memberRepository.save(StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                null,
                Instant.now()));
        StudyGroupWorkspaceFolder rootFolder = folderRepository.save(
                StudyGroupWorkspaceFolder.createRoot(owner, studyGroup, name));
        documentRepository.save(StudyGroupDocument.create(rootFolder, "README.md", "# " + name + "\n"));
        documentRepository.save(StudyGroupDocument.create(rootFolder, "일정.md", "# 일정\n"));
        return studyGroup.getId();
    }

    @Transactional(readOnly = true)
    public StudyGroupMemberListResponse getStudyGroupMembers(Long userId, Long studyGroupId) {
        requireMember(userId, studyGroupId);
        return new StudyGroupMemberListResponse(memberRepository
                .findByStudyGroupIdAndDeletedAtIsNullOrderByJoinedAtAsc(studyGroupId)
                .stream()
                .map(StudyGroupMemberListItem::from)
                .toList());
    }

    @Transactional
    public void updateStudyGroupName(Long userId, Long studyGroupId, String name) {
        requireManager(userId, studyGroupId);
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        studyGroup.updateName(name);
    }

    @Transactional
    public void updateStudyGroupVisibility(Long userId, Long studyGroupId, boolean isPrivate) {
        requireManager(userId, studyGroupId);
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        studyGroup.updatePrivate(isPrivate);
    }

    @Transactional
    public void deleteStudyGroup(Long userId, Long studyGroupId) {
        StudyGroup studyGroup = studyGroupRepository.findByIdAndDeletedAtIsNull(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        StudyGroupMember member = requireMember(userId, studyGroupId);
        if (member.getRole() != StudyGroupRole.OWNER) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
        studyGroup.getStudyGroupMembers().forEach(StudyGroupMember::delete);
        invitationRepository.findByStudyGroupIdAndDeletedAtIsNull(studyGroupId)
                .forEach(StudyGroupInvitation::delete);
        joinRequestRepository.findByStudyGroupIdAndDeletedAtIsNull(studyGroupId)
                .forEach(StudyGroupJoinRequest::delete);
        studyGroup.delete();
    }

    @Transactional
    public void leaveStudyGroup(Long userId, Long studyGroupId) {
        StudyGroupMember member = requireMember(userId, studyGroupId);
        if (member.getRole() == StudyGroupRole.OWNER) {
            StudyGroupMember nextOwner = memberRepository
                    .findFirstByStudyGroupIdAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(studyGroupId, userId)
                    .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.CANNOT_LEAVE_STUDY_GROUP));
            nextOwner.becomeOwner();
        }
        member.delete();
    }

    @Transactional
    public void transferStudyGroupOwnership(Long userId, Long studyGroupId, Long nextOwnerUserId) {
        StudyGroupMember owner = requireMember(userId, studyGroupId);
        if (owner.getRole() != StudyGroupRole.OWNER) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
        StudyGroupMember nextOwner = memberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, nextOwnerUserId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.INVALID_OWNER_TRANSFER));
        if (nextOwnerUserId.equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.INVALID_OWNER_TRANSFER);
        }
        owner.becomeMember();
        nextOwner.becomeOwner();
    }

    private StudyGroupMember requireMember(Long userId, Long studyGroupId) {
        return memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
    }

    private void requireManager(Long userId, Long studyGroupId) {
        StudyGroupRole role = requireMember(userId, studyGroupId).getRole();
        if (role != StudyGroupRole.OWNER && role != StudyGroupRole.ADMIN) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }
}
