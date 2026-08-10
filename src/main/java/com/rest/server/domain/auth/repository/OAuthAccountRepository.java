package com.rest.server.domain.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;

public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {

    Optional<OAuthAccount> findByProviderAndProviderSubjectAndDeletedAtIsNull(
            OAuthProvider provider,
            String providerSubject);
}
