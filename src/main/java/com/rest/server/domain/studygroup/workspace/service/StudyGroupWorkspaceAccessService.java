package com.rest.server.domain.studygroup.workspace.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupWorkspaceAccessService {

    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupSourceCodeRepository sourceCodeRepository;

    @Transactional(readOnly = true)
    public void assertActiveMember(Long userId, Long studyGroupId) {
        var member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public StudyGroupSourceCode getSourceCode(Long studyGroupId, Long sourceCodeId) {
        return sourceCodeRepository.findByIdAndStudyGroupIdAndDeletedAtIsNull(sourceCodeId, studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
    }
}
