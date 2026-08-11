package com.rest.server.domain.auth.security;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.service.OAuthAccountService;
import com.rest.server.domain.user.entity.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApplicationOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final OAuthAccountService oAuthAccountService;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = delegate.loadUser(userRequest);
        OAuthProvider provider = OAuthProvider.fromRegistrationId(
                userRequest.getClientRegistration().getRegistrationId());
        Object id = oAuth2User.getAttribute("id");
        if (provider != OAuthProvider.GITHUB || id == null) {
            throw new OAuth2AuthenticationException("unsupported_oauth_provider");
        }

        ExternalIdentity identity = new ExternalIdentity(
                provider,
                String.valueOf(id),
                oAuth2User.getAttribute("email"),
                false,
                oAuth2User.getAttribute("login"),
                oAuth2User.getAttribute("avatar_url"));
        Long userId = oAuthAccountService.signIn(identity).map(User::getId).orElse(null);
        return new ApplicationOAuth2User(userId, identity, oAuth2User);
    }
}
