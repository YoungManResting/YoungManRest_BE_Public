package com.rest.server.domain.vibecoach.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.rest.server.global.exception.RestApiException;
import com.rest.server.global.support.ApiSupport;

class VibeCoachUsageLimitServiceTest extends ApiSupport {

    @Autowired
    VibeCoachUsageLimitService service;

    @Autowired
    org.springframework.data.redis.core.StringRedisTemplate redisTemplate;

    @BeforeEach
    void clearRedis() {
        redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Void>) connection -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }

    @Test
    void limitsAnonymousSessionsToTenCallsPerMinute() {
        String sessionId = UUID.randomUUID().toString();

        for (int i = 0; i < 10; i++) {
            service.reserve(null, sessionId);
        }

        assertThatThrownBy(() -> service.reserve(null, sessionId))
                .isInstanceOf(RestApiException.class);
    }

    @Test
    void limitsSignedInUsersToFiftyCallsPerDayAcrossSessions() {
        for (int i = 0; i < 50; i++) {
            service.reserve(1L, UUID.randomUUID().toString());
            if ((i + 1) % 10 == 0) {
                redisTemplate.delete("vibe-coach:usage:minute:user:1");
            }
        }

        assertThatThrownBy(() -> service.reserve(1L, UUID.randomUUID().toString()))
                .isInstanceOf(RestApiException.class);
    }
}
