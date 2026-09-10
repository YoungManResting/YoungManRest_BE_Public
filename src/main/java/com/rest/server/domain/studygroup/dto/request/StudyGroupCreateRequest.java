package com.rest.server.domain.studygroup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyGroupCreateRequest(
        @NotBlank(message = "스터디 그룹 이름을 입력해 주세요.")
        @Size(max = 50, message = "스터디 그룹 이름은 50자 이하여야 합니다.")
        String name,
        @NotBlank(message = "스터디 소개를 입력해 주세요.")
        @Size(max = 500, message = "스터디 소개는 500자 이하여야 합니다.")
        String description,
        @NotNull Boolean isPrivate) {
}
