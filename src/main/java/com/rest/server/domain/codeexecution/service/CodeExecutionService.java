package com.rest.server.domain.codeexecution.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.dto.response.CodeExecutionResponse;
import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.service.JudgeClient.JudgeResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CodeExecutionService {

    private final CodeExecutionPersistenceService persistenceService;
    private final JudgeClient judgeClient;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CodeExecutionResponse execute(Long userId, Long studyGroupId, CodeExecutionRequest request) {
        CodeExecution execution = persistenceService.start(userId, studyGroupId, request);
        JudgeResult result = judgeClient.execute(request);
        return CodeExecutionResponse.from(persistenceService.complete(execution.getId(), result));
    }
}
