package com.rest.server.domain.github.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.github.entity.GitHubConnection;

public interface GitHubConnectionRepository extends JpaRepository<GitHubConnection, Long> {

    Optional<GitHubConnection> findByUserIdAndDeletedAtIsNull(Long userId);

    Optional<GitHubConnection> findByGithubInstallationIdAndDeletedAtIsNull(Long githubInstallationId);
}
