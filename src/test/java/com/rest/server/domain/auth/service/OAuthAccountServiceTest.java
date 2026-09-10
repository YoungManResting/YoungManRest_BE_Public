package com.rest.server.domain.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;
import com.rest.server.global.support.DataJpaSupport;

@Import(OAuthAccountService.class)
class OAuthAccountServiceTest extends DataJpaSupport {

    @Autowired
    OAuthAccountService oAuthAccountService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    OAuthAccountRepository oAuthAccountRepository;

    @Autowired
    GitHubConnectionRepository gitHubConnectionRepository;

    @Test
    void newProviderLoginDoesNotCreateAUserUntilRegistration() {
        ExternalIdentity identity = new ExternalIdentity(
                OAuthProvider.GOOGLE,
                "google-subject",
                "user@example.com",
                "Rested User",
                "https://example.com/avatar.png");

        assertThat(oAuthAccountService.signIn(identity)).isEmpty();
        assertThat(userRepository.count()).isZero();
        assertThat(oAuthAccountRepository.count()).isZero();

        User registeredUser = oAuthAccountService.register(identity, "쉬는개발자");
        User signedInUser = oAuthAccountService.signIn(identity).orElseThrow();

        assertThat(signedInUser.getId()).isEqualTo(registeredUser.getId());
        assertThat(signedInUser.getNickname()).isEqualTo("쉬는개발자");
        assertThat(userRepository.count()).isEqualTo(1);
        assertThat(oAuthAccountRepository.count()).isEqualTo(1);
        assertThat(gitHubConnectionRepository.count()).isZero();
    }

    @Test
    void githubLoginRegistrationDoesNotCreateAnAppInstallationConnection() {
        oAuthAccountService.register(new ExternalIdentity(
                OAuthProvider.GITHUB,
                "1234",
                "user@example.com",
                "rested-user",
                "https://avatars.githubusercontent.com/u/1234"), "쉬는개발자");

        assertThat(oAuthAccountRepository.count()).isEqualTo(1);
        assertThat(gitHubConnectionRepository.count()).isZero();
    }

    @Test
    void rejectsCaseInsensitiveDuplicateNicknameAtRegistration() {
        oAuthAccountService.register(new ExternalIdentity(
                OAuthProvider.GOOGLE,
                "first-subject",
                "first@example.com",
                "first-user",
                "https://example.com/first.png"), "RestedUser");

        assertThatThrownBy(() -> oAuthAccountService.register(new ExternalIdentity(
                OAuthProvider.GITHUB,
                "second-subject",
                "second@example.com",
                "second-user",
                "https://example.com/second.png"), "resteduser"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(UserErrorCode.DUPLICATE_NICKNAME);
    }

    @Test
    void databaseRejectsCaseInsensitiveDuplicateActiveNickname() {
        userRepository.save(User.create("RestedUser"));

        assertThatThrownBy(() -> userRepository.saveAndFlush(User.create("resteduser")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
