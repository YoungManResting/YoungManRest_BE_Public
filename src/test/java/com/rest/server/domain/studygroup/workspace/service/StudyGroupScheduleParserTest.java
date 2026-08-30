package com.rest.server.domain.studygroup.workspace.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class StudyGroupScheduleParserTest {

    private final StudyGroupScheduleParser parser = new StudyGroupScheduleParser();

    @Test
    void usesTheNewestWeekAndDateOrderWhenDeduplicatingUrls() {
        String schedule = """
                # 일정

                ## 2026-09-07 ~ 2026-09-13

                | 날짜 | 알고리즘 종류 | 문제 제목 | 문제 URL |
                | --- | --- | --- | --- |
                | 2026-09-09 | 그래프 | 이전 제목 | https://example.com/problem |

                ## 2026-09-14 ~ 2026-09-20

                | 날짜 | 알고리즘 종류 | 문제 제목 | 문제 URL |
                | --- | --- | --- | --- |
                | 2026-09-15 | 그래프 | 새 제목 | https://example.com/problem |
                | 2026-09-16 | DP | 다른 문제 | |
                """;

        assertThat(parser.parseProblems(schedule)).containsExactly(
                new StudyGroupScheduleProblem("url:https://example.com/problem", "새 제목"),
                new StudyGroupScheduleProblem("problem:2026-09-16:다른 문제", "다른 문제"));
    }

    @Test
    void ignoresEmptyProblemTitlesAndRestoresEscapedPipes() {
        String schedule = """
                ## 2026-09-14
                | 날짜 | 알고리즘 종류 | 문제 제목 | 문제 URL |
                | --- | --- | --- | --- |
                | 2026-09-14 | | | https://example.com/ignored |
                | 2026-09-15 | | A\\|B | |
                """;

        assertThat(parser.parseProblems(schedule)).isEqualTo(List.of(
                new StudyGroupScheduleProblem("problem:2026-09-15:A|B", "A|B")));
    }
}
