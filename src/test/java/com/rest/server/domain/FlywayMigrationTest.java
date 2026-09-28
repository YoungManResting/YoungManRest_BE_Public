package com.rest.server.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.rest.server.global.support.DataJpaSupport;

class FlywayMigrationTest extends DataJpaSupport {

    @Autowired
    Flyway flyway;

    @Test
    void appliesAllMigrations() {
        assertThat(flyway.info().current()).isNotNull();
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    void removesEmptyTeamCommunityBoard() {
        @SuppressWarnings("unchecked")
        java.util.List<String> slugs = em.createNativeQuery("""
                SELECT slug FROM community_board ORDER BY display_order
                """).getResultList();

        assertThat(slugs).contains("it").doesNotContain("team");
    }

    @Test
    void seedsInitialPublishedWhatIsArticles() {
        Number articleCount = (Number) em.createNativeQuery("""
                SELECT COUNT(*)
                FROM what_is_article
                WHERE status = 'PUBLISHED'
                  AND article_markdown IS NOT NULL
                  AND jsonb_array_length(faqs) > 0
                  AND jsonb_array_length(sources) > 0
                  AND slug IN (
                      '오픈소스란-무엇이며-GitHub는-어떻게-성장하고-수익을-내나요',
                      'AI-역량검사에서는-무엇을-평가하고-어떻게-준비해야-하나요',
                      'Redis를-도입해야-하는-가장-적절한-상황은-언제인가요'
                  )
                """).getSingleResult();

        assertThat(articleCount.intValue()).isEqualTo(3);
    }

    @Test
    void createsAudienceGroupsWithoutPrivateExerciseData() {
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vibe_coach_audience", Integer.class))
                .isEqualTo(4);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vibe_coach_problem", Integer.class))
                .isZero();
    }
}
