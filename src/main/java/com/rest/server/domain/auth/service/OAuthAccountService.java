package com.rest.server.domain.auth.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OAuthAccountService {

    private final UserRepository userRepository;
    private final OAuthAccountRepository oAuthAccountRepository;

    @Transactional
    public Optional<User> signIn(ExternalIdentity identity) {
        return oAuthAccountRepository
                .findByProviderAndProviderSubject(identity.provider(), identity.subject())
                .map(account -> updateExistingAccount(account, identity));
    }

    @Transactional
    public User register(ExternalIdentity identity, String nickname) {
        if (userRepository.existsByNicknameIgnoreCaseAndDeletedAtIsNull(nickname)) {
            throw new RestApiException(UserErrorCode.DUPLICATE_NICKNAME);
        }
        User user = userRepository.save(User.create(nickname));
        oAuthAccountRepository.save(OAuthAccount.create(user, identity));
        user.recordLogin();
        return user;
    }

    private User updateExistingAccount(OAuthAccount account, ExternalIdentity identity) {
        account.updateProfile(identity);
        User user = account.getUser();
        user.recordLogin();
        return user;
    }
}
