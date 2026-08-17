package com.rest.server.domain.form.dto.response;

import java.time.Instant;
import java.util.Map;

import com.rest.server.domain.form.entity.FormSubmission;

public record FormSubmissionResponse(
        Long submissionId,
        Map<String, String> answers,
        String ipAddress,
        Instant createdAt) {

    public static FormSubmissionResponse from(FormSubmission submission) {
        return new FormSubmissionResponse(
                submission.getId(),
                submission.getAnswers(),
                submission.getIpAddress(),
                submission.getCreatedAt());
    }
}
