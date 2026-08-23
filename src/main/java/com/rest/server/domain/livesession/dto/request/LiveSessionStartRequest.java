package com.rest.server.domain.livesession.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LiveSessionStartRequest(
        @NotBlank(message = "라이브세션 이름을 입력해 주세요.")
        @Size(max = 100, message = "라이브세션 이름은 100자 이하여야 합니다.")
        String sessionName,

        @NotBlank(message = "발표자 이름을 입력해 주세요.")
        @Size(max = 100, message = "발표자 이름은 100자 이하여야 합니다.")
        String presenterName,

        @Pattern(regexp = "\\d{6}", message = "비밀번호는 숫자 6자리여야 합니다.")
        String password) {
}
