package com.rest.server.domain.user.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserActivityService {

    private static final Duration RECORD_INTERVAL = Duration.ofMinutes(5);

    private final UserRepository userRepository;

    @Transactional
    public void recordActivity(Long userId) {
        Instant now = Instant.now();
        userRepository.recordActivity(userId, now, now.minus(RECORD_INTERVAL));
    }
}
