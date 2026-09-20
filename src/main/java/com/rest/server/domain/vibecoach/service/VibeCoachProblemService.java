package com.rest.server.domain.vibecoach.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemListResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemSummaryResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachAudienceResponse;
import com.rest.server.domain.vibecoach.entity.VibeCoachAudience;
import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;
import com.rest.server.domain.vibecoach.exception.VibeCoachErrorCode;
import com.rest.server.domain.vibecoach.repository.VibeCoachAudienceRepository;
import com.rest.server.domain.vibecoach.repository.VibeCoachProblemRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VibeCoachProblemService {

    private final VibeCoachAudienceRepository audienceRepository;
    private final VibeCoachProblemRepository problemRepository;

    @Transactional(readOnly = true)
    public List<VibeCoachAudienceResponse> audiences() {
        return audienceRepository.findAllByActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc()
                .stream()
                .map(VibeCoachAudienceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VibeCoachProblemListResponse problems(String audienceSlug) {
        VibeCoachAudience audience = audienceRepository.findBySlugAndActiveTrueAndDeletedAtIsNull(audienceSlug)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.PROBLEM_NOT_FOUND));
        List<VibeCoachProblemSummaryResponse> problems = problemRepository
                .findAllByAudienceSlugAndAudienceActiveTrueAndActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc(
                        audienceSlug)
                .stream()
                .map(VibeCoachProblemSummaryResponse::from)
                .toList();
        return new VibeCoachProblemListResponse(audience.getName(), audience.getSlug(), problems);
    }

    @Transactional(readOnly = true)
    public VibeCoachProblemResponse problem(String audienceSlug, Long problemId) {
        return VibeCoachProblemResponse.from(problemRepository
                .findByIdAndAudienceSlugAndAudienceActiveTrueAndActiveTrueAndDeletedAtIsNull(problemId, audienceSlug)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.PROBLEM_NOT_FOUND)));
    }

    @Transactional(readOnly = true)
    public VibeCoachTaskData task(Long problemId) {
        VibeCoachProblem problem = problemRepository.findByIdAndActiveTrueAndDeletedAtIsNull(problemId)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.PROBLEM_NOT_FOUND));
        return new VibeCoachTaskData(
                problem.getId(),
                problem.getTitle(),
                problem.getLearningObjective(),
                problem.getScenario(),
                problem.getConstraints(),
                problem.getExpectedOutput(),
                problem.getRubric(),
                problem.getExemplarPrompt(),
                problem.getExemplarResponse(),
                problem.getAudience().getEvaluationGuidelines());
    }
}
