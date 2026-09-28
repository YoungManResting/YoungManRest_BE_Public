package com.rest.server.domain;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import com.rest.server.global.support.DataJpaSupport;

class FlywayMigrationTest extends DataJpaSupport {

    @Autowired
    Flyway flyway;

    @Autowired
    DataSource dataSource;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void appliesAllMigrations() {
        assertThat(flyway.info().current()).isNotNull();
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    void removesTeamCommunityBoard() {
        @SuppressWarnings("unchecked")
        java.util.List<String> slugs = em.createNativeQuery("""
                SELECT slug FROM community_board ORDER BY display_order
                """).getResultList();

        assertThat(slugs).contains("it").doesNotContain("team");
    }

    @Test
    void removesTeamPostsCommentsAndAttachments() {
        Long userId = jdbcTemplate.queryForObject(
                "INSERT INTO users DEFAULT VALUES RETURNING user_id", Long.class);
        Long boardId = jdbcTemplate.queryForObject("""
                INSERT INTO community_board (slug, name, display_order)
                VALUES ('team', '팀 찾기', 2)
                RETURNING community_board_id
                """, Long.class);
        Long postId = jdbcTemplate.queryForObject("""
                INSERT INTO community_post (community_board_id, author_id, title, content)
                VALUES (?, ?, '팀 모집', '{}'::jsonb)
                RETURNING community_post_id
                """, Long.class, boardId, userId);
        Long commentId = jdbcTemplate.queryForObject("""
                INSERT INTO community_comment (community_post_id, author_id, content)
                VALUES (?, ?, '댓글')
                RETURNING community_comment_id
                """, Long.class, postId, userId);
        jdbcTemplate.update("""
                INSERT INTO community_comment (community_post_id, author_id, content, parent_comment_id)
                VALUES (?, ?, '답글', ?)
                """, postId, userId, commentId);
        jdbcTemplate.update("""
                INSERT INTO community_attachment (community_post_id, uploader_id, object_key, content_type, file_size)
                VALUES (?, ?, 'team-removal-test', 'image/png', 1)
                """, postId, userId);

        new ResourceDatabasePopulator(
                new ClassPathResource("db/migration/V71__remove_team_community_board.sql"))
                .execute(dataSource);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM community_board WHERE slug = 'team'", Long.class)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM community_post WHERE community_post_id = ?", Long.class, postId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM community_comment WHERE community_post_id = ?", Long.class, postId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM community_attachment WHERE community_post_id = ?", Long.class, postId)).isZero();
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
