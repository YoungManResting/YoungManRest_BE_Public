package com.rest.server.domain.auth.security;

import com.rest.server.domain.auth.entity.ExternalIdentity;

public interface ApplicationUserPrincipal {

    Long userId();

    ExternalIdentity identity();

    void completeRegistration(Long userId);
}
