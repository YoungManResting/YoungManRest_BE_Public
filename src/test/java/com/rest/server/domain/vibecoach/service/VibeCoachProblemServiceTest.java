package com.rest.server.domain.vibecoach.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemListResponse;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachProblemResponse;
import com.rest.server.global.support.DataJpaSupport;

@Import(VibeCoachProblemService.class)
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
    void returnsProblemContentByAudienceAndId() {
        VibeCoachProblemResponse response = service.problem("대학생", 1L);

        assertThat(response.slug()).isEqualTo("과제-마감과-약속을-함께-지키는-시간표");
        assertThat(response.constraints().size()).isEqualTo(8);
        assertThat(response.rubric().size()).isEqualTo(4);
        assertThat(response.thumbnailUrl()).isNull();
    }
}
