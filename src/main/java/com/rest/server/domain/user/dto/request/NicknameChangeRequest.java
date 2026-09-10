package com.rest.server.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NicknameChangeRequest(
        @NotBlank(message = "닉네임을 입력해 주세요.")
        @Size(min = 2, max = 16, message = "닉네임은 2자 이상 16자 이하여야 합니다.")
        @Pattern(regexp = "^[\\w가-힣-]+$", message = "한글, 영문, 숫자와 -, _ 만 사용할 수 있습니다.")
        String nickname) {
}
