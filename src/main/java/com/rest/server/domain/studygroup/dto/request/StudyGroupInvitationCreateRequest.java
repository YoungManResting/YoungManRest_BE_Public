package com.rest.server.domain.studygroup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupInvitationCreateRequest(
        @NotBlank(message = "초대할 유저의 닉네임을 입력해 주세요.")
        @Size(max = 50, message = "닉네임은 50자 이하여야 합니다.")
        String nickname) {
}
