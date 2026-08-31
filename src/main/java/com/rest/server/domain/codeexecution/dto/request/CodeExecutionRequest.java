package com.rest.server.domain.codeexecution.dto.request;

import java.nio.charset.StandardCharsets;

import com.rest.server.domain.codeexecution.entity.CodeExecutionLanguage;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record CodeExecutionRequest(
        @NotNull(message = "실행 언어를 선택해 주세요.")
        CodeExecutionLanguage language,

        @NotNull(message = "소스 코드를 입력해 주세요.")
        String sourceCode,

        @NotNull(message = "표준 입력은 null일 수 없습니다.")
        String standardInput) {

    private static final int MAX_SOURCE_BYTES = 256 * 1024;
    private static final int MAX_INPUT_BYTES = 256 * 1024;

    @AssertTrue(message = "소스 코드는 256KiB 이하여야 합니다.")
    public boolean isSourceCodeWithinLimit() {
        return sourceCode == null || sourceCode.getBytes(StandardCharsets.UTF_8).length <= MAX_SOURCE_BYTES;
    }

    @AssertTrue(message = "표준 입력은 256KiB 이하여야 합니다.")
    public boolean isStandardInputWithinLimit() {
        return standardInput == null || standardInput.getBytes(StandardCharsets.UTF_8).length <= MAX_INPUT_BYTES;
    }
}
