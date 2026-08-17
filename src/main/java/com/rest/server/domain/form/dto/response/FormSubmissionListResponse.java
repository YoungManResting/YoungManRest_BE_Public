package com.rest.server.domain.form.dto.response;

import java.util.List;

public record FormSubmissionListResponse(List<FormSubmissionResponse> submissions) {
}
