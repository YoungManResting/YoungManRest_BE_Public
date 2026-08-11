package com.rest.server.domain.auth.security;

import java.io.Serial;
import java.io.Serializable;

import com.rest.server.domain.auth.entity.ExternalIdentity;

public final class MobileUserPrincipal implements ApplicationUserPrincipal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;

    public MobileUserPrincipal(Long userId) {
        this.userId = userId;
    }

    @Override
    public Long userId() {
        return userId;
    }

    @Override
    public ExternalIdentity identity() {
        return null;
    }

    @Override
    public void completeRegistration(Long userId) {
        throw new IllegalStateException("Mobile registration must be completed before session exchange");
    }
}
