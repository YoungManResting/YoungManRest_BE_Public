package com.rest.server.domain.studygroup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupDocumentService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupMembershipService {

    private final StudyGroupMemberRepository memberRepository;
    private final StudyGroupDocumentService documentService;

    @Transactional(readOnly = true)
    public StudyGroupMember requireManager(Long userId, Long studyGroupId) {
        StudyGroupMember member = memberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (member.getRole() != StudyGroupRole.OWNER && member.getRole() != StudyGroupRole.ADMIN) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
        return member;
    }

    @Transactional
    public void addMember(StudyGroup studyGroup, User user) {
        if (memberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroup.getId(), user.getId())
                .isPresent()) {
            throw new RestApiException(StudyGroupErrorCode.ALREADY_STUDY_GROUP_MEMBER);
        }
        memberRepository.save(StudyGroupMember.create(
                user,
                studyGroup,
                StudyGroupRole.MEMBER,
                null,
                java.time.Instant.now()));
        documentService.reconcileScheduleForStudyGroup(studyGroup.getId());
    }
}
