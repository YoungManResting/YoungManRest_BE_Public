package com.rest.server.domain.auth.security;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.rest.server.domain.auth.entity.ExternalIdentity;

public final class ApplicationOidcUser implements OidcUser, ApplicationUserPrincipal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private final ExternalIdentity identity;
    private final Collection<? extends GrantedAuthority> authorities;
    private final Map<String, Object> claims;
    private final OidcIdToken idToken;
    private final OidcUserInfo userInfo;
    private final String name;

    public ApplicationOidcUser(Long userId, ExternalIdentity identity, OidcUser delegate) {
        this.userId = userId;
        this.identity = identity;
        this.authorities = delegate.getAuthorities();
        this.claims = delegate.getClaims();
        this.idToken = delegate.getIdToken();
        this.userInfo = delegate.getUserInfo();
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
    public Map<String, Object> getClaims() {
        return claims;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return claims;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public OidcIdToken getIdToken() {
        return idToken;
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return userInfo;
    }

    @Override
    public String getName() {
        return name;
    }
}
