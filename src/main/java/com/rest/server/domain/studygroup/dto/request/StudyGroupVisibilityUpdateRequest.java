package com.rest.server.domain.studygroup.dto.request;

import jakarta.validation.constraints.NotNull;

public record StudyGroupVisibilityUpdateRequest(@NotNull Boolean isPrivate) {
}
