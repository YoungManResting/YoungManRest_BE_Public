package com.rest.server.domain.vibecoach.service;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.vibecoach.exception.VibeCoachErrorCode;
import com.rest.server.global.exception.RestApiException;

@Service
public class VibeCoachUsageLimitService {

    private static final long MINUTE_LIMIT = 10;
    private static final long DAILY_LIMIT = 50;
    private static final DefaultRedisScript<Long> RESERVE = new DefaultRedisScript<>("""
            local minuteCount = tonumber(redis.call('GET', KEYS[1]) or '0')
            if minuteCount >= tonumber(ARGV[1]) then
                return 1
            end
            local dailyCount = tonumber(redis.call('GET', KEYS[2]) or '0')
            if dailyCount >= tonumber(ARGV[2]) then
                return 2
            end
            if redis.call('INCR', KEYS[1]) == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[3])
            end
            if redis.call('INCR', KEYS[2]) == 1 then
                redis.call('EXPIRE', KEYS[2], ARGV[4])
            end
            return 0
            """, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final ZoneId businessTimeZone;

    public VibeCoachUsageLimitService(
            StringRedisTemplate redisTemplate,
            @Value("${app.business-time-zone}") String businessTimeZone) {
        this.redisTemplate = redisTemplate;
        this.businessTimeZone = ZoneId.of(businessTimeZone);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void reserve(Long userId, String sessionId) {
        ZonedDateTime now = ZonedDateTime.now(businessTimeZone);
        String subject = userId == null ? "session:" + sessionId : "user:" + userId;
        String minuteKey = "vibe-coach:usage:minute:" + subject;
        String dailyKey = "vibe-coach:usage:daily:" + now.toLocalDate() + ":" + subject;
        long secondsUntilMidnight = Math.max(1, Duration.between(
                now, now.toLocalDate().plusDays(1).atStartOfDay(businessTimeZone)).getSeconds());

        Long result = redisTemplate.execute(
                RESERVE,
                List.of(minuteKey, dailyKey),
                Long.toString(MINUTE_LIMIT),
                Long.toString(DAILY_LIMIT),
                "60",
                Long.toString(secondsUntilMidnight));
        if (result == null || result != 0) {
            throw new RestApiException(VibeCoachErrorCode.RATE_LIMITED);
        }
    }
}
