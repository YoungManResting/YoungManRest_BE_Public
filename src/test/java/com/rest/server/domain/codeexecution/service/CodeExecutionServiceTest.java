package com.rest.server.domain.codeexecution.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.dto.response.CodeExecutionResponse;
import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.entity.CodeExecutionLanguage;
import com.rest.server.domain.codeexecution.entity.CodeExecutionStatus;
import com.rest.server.domain.codeexecution.exception.CodeExecutionErrorCode;
import com.rest.server.domain.codeexecution.service.JudgeClient.JudgeResult;
import com.rest.server.global.exception.RestApiException;

class CodeExecutionServiceTest {

    @Test
    void persistsRunningLogThenCallsJudgeThenPersistsResult() {
        CodeExecutionPersistenceService persistenceService = mock(CodeExecutionPersistenceService.class);
        JudgeClient judgeClient = mock(JudgeClient.class);
        CodeExecution execution = mock(CodeExecution.class);
        CodeExecution completed = mock(CodeExecution.class);
        CodeExecutionRequest request = new CodeExecutionRequest(
                CodeExecutionLanguage.PYTHON,
                "print(input())",
                "hello");
        JudgeResult judgeResult = new JudgeResult(
                CodeExecutionStatus.SUCCESS,
                "hello\n",
                "",
                0,
                12L,
                false);

        when(execution.getId()).thenReturn(1L);
        when(persistenceService.start(2L, 3L, request)).thenReturn(execution);
        when(judgeClient.execute(request)).thenReturn(judgeResult);
        when(persistenceService.complete(1L, judgeResult)).thenReturn(completed);
        when(completed.getId()).thenReturn(1L);
        when(completed.getStatus()).thenReturn(CodeExecutionStatus.SUCCESS);
        when(completed.getStdout()).thenReturn("hello\n");
        when(completed.getStderr()).thenReturn("");
        when(completed.getExitCode()).thenReturn(0);
        when(completed.getDurationMs()).thenReturn(12L);

        CodeExecutionResponse response = new CodeExecutionService(persistenceService, judgeClient)
                .execute(2L, 3L, request);

        InOrder order = inOrder(persistenceService, judgeClient);
        order.verify(persistenceService).start(2L, 3L, request);
        order.verify(judgeClient).execute(request);
        order.verify(persistenceService).complete(1L, judgeResult);
        assertThat(response.status()).isEqualTo(CodeExecutionStatus.SUCCESS);
        assertThat(response.stdout()).isEqualTo("hello\n");
    }

    @Test
    void completesTheExecutionLogThenReturnsTooManyRequestsWhenJudgeIsAtCapacity() {
        CodeExecutionPersistenceService persistenceService = mock(CodeExecutionPersistenceService.class);
        JudgeClient judgeClient = mock(JudgeClient.class);
        CodeExecution execution = mock(CodeExecution.class);
        CodeExecutionRequest request = new CodeExecutionRequest(
                CodeExecutionLanguage.PYTHON,
                "print(1)",
                "");

        when(execution.getId()).thenReturn(1L);
        when(persistenceService.start(2L, 3L, request)).thenReturn(execution);
        when(judgeClient.execute(request)).thenThrow(new JudgeCapacityExceededException());

        RestApiException exception = org.assertj.core.api.Assertions.catchThrowableOfType(
                () -> new CodeExecutionService(persistenceService, judgeClient).execute(2L, 3L, request),
                RestApiException.class);

        assertThat(exception.getErrorCode()).isEqualTo(CodeExecutionErrorCode.CAPACITY_EXCEEDED);
        verify(persistenceService).complete(1L, JudgeResult.systemError());
    }
}
