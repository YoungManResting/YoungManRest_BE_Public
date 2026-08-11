package com.rest.server.domain.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;
    private final GitHubConnectionRepository gitHubConnectionRepository;

    @Transactional(readOnly = true)
    public User getRequiredUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUserResponse(Long userId) {
        User user = getRequiredUser(userId);
        return CurrentUserResponse.from(
                user,
                gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId).orElse(null));
    }
}
