package com.rest.server.domain.codeexecution.dto.response;

import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.entity.CodeExecutionStatus;

public record CodeExecutionResponse(
        Long executionId,
        CodeExecutionStatus status,
        String stdout,
        String stderr,
        Integer exitCode,
        Long durationMs,
        boolean outputTruncated) {

    public static CodeExecutionResponse from(CodeExecution execution) {
        return new CodeExecutionResponse(
                execution.getId(),
                execution.getStatus(),
                execution.getStdout(),
                execution.getStderr(),
                execution.getExitCode(),
                execution.getDurationMs(),
                execution.isOutputTruncated());
    }
}
