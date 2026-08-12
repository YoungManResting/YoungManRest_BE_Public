package com.rest.server.domain.studygroup.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListItem;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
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
                                StudyGroupMemberStatus.ACTIVE)))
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
        return studyGroup.getId();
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
}
