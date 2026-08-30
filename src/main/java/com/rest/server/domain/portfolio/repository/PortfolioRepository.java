package com.rest.server.domain.portfolio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.portfolio.entity.Portfolio;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    Optional<Portfolio> findByUserIdAndDeletedAtIsNull(Long userId);

    Optional<Portfolio> findByUserIdAndPublishedTrueAndDeletedAtIsNull(Long userId);
}
