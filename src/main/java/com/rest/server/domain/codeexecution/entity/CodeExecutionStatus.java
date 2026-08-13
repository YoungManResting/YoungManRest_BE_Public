package com.rest.server.domain.codeexecution.entity;

public enum CodeExecutionStatus {
    RUNNING,
    SUCCESS,
    COMPILE_ERROR,
    RUNTIME_ERROR,
    TIME_LIMIT_EXCEEDED,
    MEMORY_LIMIT_EXCEEDED,
    OUTPUT_LIMIT_EXCEEDED,
    SYSTEM_ERROR
}
