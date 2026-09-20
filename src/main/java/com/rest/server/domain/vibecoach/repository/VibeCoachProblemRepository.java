package com.rest.server.domain.vibecoach.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemSummaryResponse;
import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;

public interface VibeCoachProblemRepository extends JpaRepository<VibeCoachProblem, Long> {

    @Query("""
            select new com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemSummaryResponse(
                p.id, p.slug, p.title, p.thumbnailUrl, p.thumbnailAlt, p.displayOrder)
            from VibeCoachProblem p
            where p.audience.id = :audienceId and p.active = true and p.deletedAt is null
            order by p.displayOrder
            """)
    List<VibeCoachProblemSummaryResponse> findSummariesByAudienceId(Short audienceId);

    Optional<VibeCoachProblem> findByIdAndAudienceSlugAndAudienceActiveTrueAndActiveTrueAndDeletedAtIsNull(
            Long id, String audienceSlug);

    Optional<VibeCoachProblem> findByIdAndActiveTrueAndDeletedAtIsNull(Long id);
}
