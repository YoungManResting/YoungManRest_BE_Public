package com.rest.server.domain.vibecoach.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;

public interface VibeCoachProblemRepository extends JpaRepository<VibeCoachProblem, Long> {

    List<VibeCoachProblem> findAllByAudienceSlugAndAudienceActiveTrueAndActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc(
            String audienceSlug);

    Optional<VibeCoachProblem> findByIdAndAudienceSlugAndAudienceActiveTrueAndActiveTrueAndDeletedAtIsNull(
            Long id, String audienceSlug);

    Optional<VibeCoachProblem> findByIdAndActiveTrueAndDeletedAtIsNull(Long id);
}
