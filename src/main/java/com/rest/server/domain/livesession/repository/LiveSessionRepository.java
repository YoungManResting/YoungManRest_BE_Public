package com.rest.server.domain.livesession.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.livesession.entity.LiveSession;

public interface LiveSessionRepository extends JpaRepository<LiveSession, Long> {

    Optional<LiveSession> findBySlugAndDeletedAtIsNull(String slug);

    Optional<LiveSession> findBySlugAndActiveTrueAndDeletedAtIsNull(String slug);

    Optional<LiveSession> findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc();
}
