package com.rest.server.domain.codeexecution.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.rest.server.domain.codeexecution.entity.CodeExecutionStatus;
import com.rest.server.domain.codeexecution.service.JudgeClient.JudgeResult;

class JudgeClientTest {

    @Test
    void hidesInternalDetailsForSystemErrors() {
        JudgeResult result = new JudgeResult(
                CodeExecutionStatus.SYSTEM_ERROR,
                "internal output",
                "docker host 10.0.0.1",
                1,
                1L,
                false).sanitized();

        assertThat(result.stdout()).isEmpty();
        assertThat(result.stderr()).isEqualTo("코드를 실행하지 못했습니다. 잠시 후 다시 시도해 주세요.");
        assertThat(result.exitCode()).isNull();
    }

    @Test
    void removesSandboxPathAndAnsiControlSequences() {
        JudgeResult result = new JudgeResult(
                CodeExecutionStatus.RUNTIME_ERROR,
                "\u001b[31moutput\u001b[0m",
                "  File \"/sandbox/job-123/Main.py\", line 1",
                1,
                4L,
                false).sanitized();

        assertThat(result.stdout()).isEqualTo("output");
        assertThat(result.stderr()).contains("Main.py").doesNotContain("sandbox").doesNotContain("job-123");
    }
}
