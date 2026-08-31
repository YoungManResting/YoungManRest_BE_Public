package com.rest.server.domain.codeexecution.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.dto.response.CodeExecutionResponse;
import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.exception.CodeExecutionErrorCode;
import com.rest.server.domain.codeexecution.service.JudgeClient.JudgeResult;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CodeExecutionService {

    private final CodeExecutionPersistenceService persistenceService;
    private final JudgeClient judgeClient;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CodeExecutionResponse execute(Long userId, Long studyGroupId, CodeExecutionRequest request) {
        CodeExecution execution = persistenceService.start(userId, studyGroupId, request);
        JudgeResult result;
        try {
            result = judgeClient.execute(request);
        } catch (JudgeCapacityExceededException exception) {
            persistenceService.complete(execution.getId(), JudgeResult.systemError());
            throw new RestApiException(CodeExecutionErrorCode.CAPACITY_EXCEEDED);
        }
        return CodeExecutionResponse.from(persistenceService.complete(execution.getId(), result));
    }
}
