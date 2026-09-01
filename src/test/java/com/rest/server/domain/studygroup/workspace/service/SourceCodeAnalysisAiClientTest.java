package com.rest.server.domain.studygroup.workspace.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.ai.openai.api.ResponseFormat;
import org.springframework.test.util.ReflectionTestUtils;

class SourceCodeAnalysisAiClientTest {

    @Test
    void requestsStrictJsonSchemaForSourceCodeAnalysis() {
        ResponseFormat responseFormat = (ResponseFormat) ReflectionTestUtils.getField(
                SourceCodeAnalysisAiClient.class, "RESPONSE_FORMAT");

        assertThat(responseFormat.getType()).isEqualTo(ResponseFormat.Type.JSON_SCHEMA);
        assertThat(responseFormat.getJsonSchema().getStrict()).isTrue();
        assertThat(responseFormat.getJsonSchema().getSchema())
                .containsEntry("additionalProperties", false)
                .containsKey("required");
    }
}
