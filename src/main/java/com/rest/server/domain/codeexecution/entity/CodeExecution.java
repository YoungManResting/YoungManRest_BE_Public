package com.rest.server.domain.codeexecution.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "code_execution")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodeExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_execution_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "study_group_id", nullable = false)
    private Long studyGroupId;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 20)
    private CodeExecutionLanguage language;

    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;

    @Column(name = "standard_input", nullable = false, columnDefinition = "TEXT")
    private String standardInput;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private CodeExecutionStatus status;

    @Column(name = "stdout", nullable = false, columnDefinition = "TEXT")
    private String stdout;

    @Column(name = "stderr", nullable = false, columnDefinition = "TEXT")
    private String stderr;

    @Column(name = "exit_code")
    private Integer exitCode;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "output_truncated", nullable = false)
    private boolean outputTruncated;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    private CodeExecution(
            Long userId,
            Long studyGroupId,
            CodeExecutionLanguage language,
            String sourceCode,
            String standardInput) {
        this.userId = userId;
        this.studyGroupId = studyGroupId;
        this.language = language;
        this.sourceCode = sourceCode;
        this.standardInput = standardInput;
        this.status = CodeExecutionStatus.RUNNING;
        this.stdout = "";
        this.stderr = "";
        this.outputTruncated = false;
        this.createdAt = Instant.now();
    }

    public static CodeExecution start(
            Long userId,
            Long studyGroupId,
            CodeExecutionLanguage language,
            String sourceCode,
            String standardInput) {
        return new CodeExecution(userId, studyGroupId, language, sourceCode, standardInput);
    }

    public void complete(
            CodeExecutionStatus status,
            String stdout,
            String stderr,
            Integer exitCode,
            Long durationMs,
            boolean outputTruncated) {
        this.status = status;
        this.stdout = stdout;
        this.stderr = stderr;
        this.exitCode = exitCode;
        this.durationMs = durationMs;
        this.outputTruncated = outputTruncated;
        this.completedAt = Instant.now();
    }
}
