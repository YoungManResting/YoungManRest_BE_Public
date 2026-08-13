package com.rest.server.domain.codeexecution.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.exception.CodeExecutionErrorCode;
import com.rest.server.domain.codeexecution.repository.CodeExecutionRepository;
import com.rest.server.domain.codeexecution.service.JudgeClient.JudgeResult;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CodeExecutionPersistenceService {

    private final CodeExecutionRepository codeExecutionRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;

    @Transactional
    public CodeExecution start(Long userId, Long studyGroupId, CodeExecutionRequest request) {
        boolean isActiveMember = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .filter(member -> member.getStatus() == StudyGroupMemberStatus.ACTIVE)
                .isPresent();
        if (!isActiveMember) {
            throw new RestApiException(CodeExecutionErrorCode.FORBIDDEN);
        }

        return codeExecutionRepository.save(CodeExecution.start(
                userId,
                studyGroupId,
                request.language(),
                request.sourceCode(),
                request.standardInput()));
    }

    @Transactional
    public CodeExecution complete(Long executionId, JudgeResult result) {
        CodeExecution execution = codeExecutionRepository.findById(executionId)
                .orElseThrow(() -> new IllegalStateException("Code execution log is missing"));
        execution.complete(
                result.status(),
                result.stdout(),
                result.stderr(),
                result.exitCode(),
                result.durationMs(),
                result.outputTruncated());
        return execution;
    }
}
