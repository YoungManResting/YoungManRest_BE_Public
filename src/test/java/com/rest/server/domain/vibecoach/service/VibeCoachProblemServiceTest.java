package com.rest.server.domain.vibecoach.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemListResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemResponse;
import com.rest.server.global.support.DataJpaSupport;

@Import(VibeCoachProblemService.class)
@Sql("/fixtures/vibe-coach.sql")
class VibeCoachProblemServiceTest extends DataJpaSupport {

    @Autowired
    VibeCoachProblemService service;

    @Test
    void listsActiveAudiencesInDisplayOrder() {
        assertThat(service.audiences())
                .extracting(audience -> audience.name())
                .containsExactly("초·중·고등학생", "대학생", "직장인", "시니어");
    }

    @Test
    void listsUniversityProblemsInDisplayOrder() {
        VibeCoachProblemListResponse response = service.problems("대학생");

        assertThat(response.audienceName()).isEqualTo("대학생");
        assertThat(response.problems()).hasSize(50);
        assertThat(response.problems()).extracting(problem -> problem.id())
                .containsExactlyElementsOf(java.util.stream.LongStream.rangeClosed(1, 50).boxed().toList());
    }

    @Test
    void listsSchoolProblemsInDisplayOrder() {
        VibeCoachProblemListResponse response = service.problems("초-중-고등학생");

        assertThat(response.audienceName()).isEqualTo("초·중·고등학생");
        assertThat(response.problems()).hasSize(50);
        assertThat(response.problems()).extracting(problem -> problem.displayOrder())
                .containsExactlyElementsOf(java.util.stream.IntStream.rangeClosed(1, 50).boxed().toList());
    }

    @Test
    void excludesInactiveAndDeletedProblemsFromSummaries() {
        em.createNativeQuery("update vibe_coach_problem set active = false where problem_id = 1")
                .executeUpdate();
        em.createNativeQuery("update vibe_coach_problem set deleted_at = current_timestamp where problem_id = 2")
                .executeUpdate();
        em.clear();

        assertThat(service.problems("대학생").problems())
                .extracting(problem -> problem.id())
                .containsExactlyElementsOf(java.util.stream.LongStream.rangeClosed(3, 50).boxed().toList());
    }

    @Test
    void returnsProblemContentByAudienceAndId() {
        VibeCoachProblemResponse response = service.problem("대학생", 1L);

        assertThat(response.slug()).isEqualTo("example-1");
        assertThat(response.constraints().size()).isEqualTo(8);
        assertThat(response.rubric().size()).isEqualTo(4);
        assertThat(response.thumbnailUrl()).isNull();
    }

    @Test
    void listsNewAudiencesAndReturnsEveryExerciseWithItsOwnContent() {
        for (String audience : java.util.List.of("직장인", "시니어")) {
            VibeCoachProblemListResponse response = service.problems(audience);
            assertThat(response.problems()).hasSize(25);
            assertThat(response.problems()).extracting(problem -> problem.displayOrder())
                    .containsExactlyElementsOf(java.util.stream.IntStream.rangeClosed(1, 25).boxed().toList());
            for (var summary : response.problems()) {
                VibeCoachProblemResponse problem = service.problem(audience, summary.id());
                assertThat(problem.audienceName()).isEqualTo(audience);
                assertThat(problem.scenario()).isNotBlank();
                assertThat(problem.exemplarPrompt()).isNotBlank();
                assertThat(problem.exemplarResponse()).isNotBlank();
                assertThat(problem.rubric().size()).isEqualTo(4);
                assertThat(service.task(summary.id()).evaluationGuidelines()
                        .path("normalizedScoring").path("maximumScorePerQuestion").asInt()).isEqualTo(100);
            }
        }
    }
}
