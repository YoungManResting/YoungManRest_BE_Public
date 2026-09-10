package com.rest.server.domain.aicompetency.exception;

import com.rest.server.global.exception.RestApiException;
import lombok.Getter;

@Getter
public class AiChatRateLimitException extends RestApiException {
    private final long retryAfterSeconds;

    public AiChatRateLimitException(long retryAfterSeconds) {
        super(AiCompetencyErrorCode.CHAT_RATE_LIMITED);
        this.retryAfterSeconds = retryAfterSeconds;
    }
}

