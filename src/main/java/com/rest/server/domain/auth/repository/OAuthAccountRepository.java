package com.rest.server.domain.auth.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;

public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {

    Optional<OAuthAccount> findByProviderAndProviderSubject(
            OAuthProvider provider,
            String providerSubject);

    Optional<OAuthAccount> findByUserId(Long userId);

    List<OAuthAccount> findByUserIdIn(Collection<Long> userIds);
}
