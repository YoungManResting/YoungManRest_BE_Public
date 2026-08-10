package com.rest.server.domain.auth.security;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import com.rest.server.domain.auth.entity.ExternalIdentity;

public final class ApplicationOAuth2User implements OAuth2User, ApplicationUserPrincipal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private final ExternalIdentity identity;
    private final Collection<? extends GrantedAuthority> authorities;
    private final Map<String, Object> attributes;
    private final String name;

    public ApplicationOAuth2User(Long userId, ExternalIdentity identity, OAuth2User delegate) {
        this.userId = userId;
        this.identity = identity;
        this.authorities = delegate.getAuthorities();
        this.attributes = delegate.getAttributes();
        this.name = delegate.getName();
    }

    @Override
    public Long userId() {
        return userId;
    }

    @Override
    public ExternalIdentity identity() {
        return identity;
    }

    @Override
    public void completeRegistration(Long userId) {
        this.userId = userId;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getName() {
        return name;
    }
}
