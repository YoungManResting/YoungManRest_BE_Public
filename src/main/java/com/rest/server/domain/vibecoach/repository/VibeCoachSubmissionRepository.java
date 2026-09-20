package com.rest.server.domain.vibecoach.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.vibecoach.entity.VibeCoachSubmission;

public interface VibeCoachSubmissionRepository extends JpaRepository<VibeCoachSubmission, Long> {
}
