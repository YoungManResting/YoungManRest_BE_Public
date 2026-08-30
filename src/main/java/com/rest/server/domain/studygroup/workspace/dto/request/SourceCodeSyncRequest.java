package com.rest.server.domain.studygroup.workspace.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SourceCodeSyncRequest(
        @NotNull @Size(max = 200) List<@Valid SourceCodeProblemRequest> problems) {
}
