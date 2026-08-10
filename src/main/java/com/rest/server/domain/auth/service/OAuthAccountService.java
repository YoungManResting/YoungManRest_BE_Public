package com.rest.server.domain.auth.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OAuthAccountService {

    private final UserRepository userRepository;
    private final OAuthAccountRepository oAuthAccountRepository;
    private final GitHubConnectionRepository gitHubConnectionRepository;

    @Transactional
    public Optional<User> signIn(ExternalIdentity identity) {
        return oAuthAccountRepository
                .findByProviderAndProviderSubjectAndDeletedAtIsNull(identity.provider(), identity.subject())
                .map(account -> updateExistingAccount(account, identity));
    }

    @Transactional
    public User register(ExternalIdentity identity, String nickname) {
        User user = userRepository.save(User.create(nickname));
        oAuthAccountRepository.save(OAuthAccount.create(user, identity));
        updateGitHubConnection(user, identity);
        user.recordLogin();
        return user;
    }

    private User updateExistingAccount(OAuthAccount account, ExternalIdentity identity) {
        account.updateProfile(identity);
        User user = account.getUser();
        user.recordLogin();
        updateGitHubConnection(user, identity);
        return user;
    }

    private void updateGitHubConnection(User user, ExternalIdentity identity) {
        if (identity.provider() != OAuthProvider.GITHUB) {
            return;
        }
        GitHubConnection connection = gitHubConnectionRepository
                .findByUserIdAndDeletedAtIsNull(user.getId())
                .orElseGet(() -> GitHubConnection.create(user, identity));
        connection.updateProfile(identity);
        gitHubConnectionRepository.save(connection);
    }
}
