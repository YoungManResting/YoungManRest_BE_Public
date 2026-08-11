package com.rest.server.domain.studygroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupUpdateRequest(
        @JsonProperty("StudyGroupName")
        @NotBlank(message = "스터디 그룹 이름을 입력해 주세요.")
        @Size(max = 50, message = "스터디 그룹 이름은 50자 이하여야 합니다.")
        String studyGroupName) {
}
