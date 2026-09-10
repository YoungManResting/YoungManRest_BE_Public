package com.rest.server.domain.studygroup.dto.request;

import jakarta.validation.constraints.NotBlank;

public record StudyGroupInvitationSendRequest(
        @NotBlank(message = "초대할 사용자의 닉네임을 입력해 주세요.")
        String nickname) {
}
