package com.rest.server.domain.vibecoach.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.vibecoach.entity.VibeCoachAudience;

public interface VibeCoachAudienceRepository extends JpaRepository<VibeCoachAudience, Short> {

    Optional<VibeCoachAudience> findBySlugAndActiveTrueAndDeletedAtIsNull(String slug);

    List<VibeCoachAudience> findAllByActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc();
}
