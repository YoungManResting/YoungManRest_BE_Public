package com.rest.server.domain.livesession.dto.request;

import jakarta.validation.constraints.Pattern;

public record LiveSessionVerifyRequest(
        @Pattern(regexp = "\\d{6}", message = "비밀번호는 숫자 6자리여야 합니다.")
        String password) {
}
