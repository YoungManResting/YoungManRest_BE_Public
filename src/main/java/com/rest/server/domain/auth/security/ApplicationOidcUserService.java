package com.rest.server.domain.auth.security;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.service.OAuthAccountService;
import com.rest.server.domain.user.entity.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApplicationOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OAuthAccountService oAuthAccountService;
    private final OidcUserService delegate = new OidcUserService();

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = delegate.loadUser(userRequest);
        OAuthProvider provider = OAuthProvider.fromRegistrationId(
                userRequest.getClientRegistration().getRegistrationId());

        String displayName = provider == OAuthProvider.GOOGLE ? oidcUser.getFullName() : null;
        String avatarUrl = provider == OAuthProvider.GOOGLE ? oidcUser.getPicture() : null;
        ExternalIdentity identity = new ExternalIdentity(
                provider,
                oidcUser.getSubject(),
                oidcUser.getEmail(),
                Boolean.TRUE.equals(oidcUser.getEmailVerified()),
                displayName,
                avatarUrl);
        Long userId = oAuthAccountService.signIn(identity).map(User::getId).orElse(null);
        return new ApplicationOidcUser(userId, identity, oidcUser);
    }
}
