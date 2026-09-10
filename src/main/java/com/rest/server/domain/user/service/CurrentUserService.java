package com.rest.server.domain.user.service;

import java.time.Instant;
import java.time.ZoneId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.auth.repository.OAuthAccountRepository;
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

    private static final ZoneId KOREA_STANDARD_TIME = ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final GitHubConnectionRepository gitHubConnectionRepository;
    private final OAuthAccountRepository oAuthAccountRepository;

    @Transactional(readOnly = true)
    public User getRequiredUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUserResponse(Long userId) {
        User user = getRequiredUser(userId);
        return toCurrentUserResponse(user);
    }

    @Transactional
    public CurrentUserResponse changeNickname(Long userId, String nickname) {
        User user = getRequiredUser(userId);
        Instant now = Instant.now();
        if (user.getLastNicknameChangedAt() != null
                && user.getLastNicknameChangedAt().atZone(KOREA_STANDARD_TIME).toLocalDate()
                        .equals(now.atZone(KOREA_STANDARD_TIME).toLocalDate())) {
            throw new RestApiException(UserErrorCode.NICKNAME_CHANGE_LIMIT_EXCEEDED);
        }
        if (userRepository.existsByNicknameIgnoreCaseAndDeletedAtIsNullAndIdNot(nickname, userId)) {
            throw new RestApiException(UserErrorCode.DUPLICATE_NICKNAME);
        }
        user.changeNickname(nickname, now);
        return toCurrentUserResponse(user);
    }

    private CurrentUserResponse toCurrentUserResponse(User user) {
        return CurrentUserResponse.from(
                user,
                gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(user.getId()).orElse(null),
                oAuthAccountRepository.findByUserId(user.getId())
                        .map(account -> account.getProvider())
                        .orElse(null));
    }
}
