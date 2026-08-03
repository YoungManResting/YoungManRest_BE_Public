package com.rest.server.domain.user.service;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getRequiredUser(OAuth2User principal) {
        Object id = principal.getAttribute("id");
        if (!(id instanceof Number githubUserId)) {
            throw new RestApiException(UserErrorCode.NOT_FOUND_USER);
        }

        return userRepository.findByGithubUserIdAndDeletedAtIsNull(githubUserId.longValue())
                .orElseThrow(() -> new RestApiException(GithubErrorCode.NOT_FOUND_GITHUB_USER));
    }
}
