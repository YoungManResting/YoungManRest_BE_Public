package com.rest.server.domain.codeexecution.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.rest.server.domain.codeexecution.entity.CodeExecutionLanguage;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class CodeExecutionRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void acceptsSourceAndInputWithinUtf8ByteLimits() {
        CodeExecutionRequest request = new CodeExecutionRequest(
                CodeExecutionLanguage.PYTHON,
                "가".repeat(87_381),
                "가".repeat(87_381));

        assertThat(VALIDATOR.validate(request)).isEmpty();
    }

    @Test
    void rejectsSourceLargerThan256KiBInUtf8Bytes() {
        CodeExecutionRequest request = new CodeExecutionRequest(
                CodeExecutionLanguage.PYTHON,
                "가".repeat(87_382),
                "");

        Set<ConstraintViolation<CodeExecutionRequest>> violations = VALIDATOR.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("소스 코드는 256KiB 이하여야 합니다.");
    }
}
