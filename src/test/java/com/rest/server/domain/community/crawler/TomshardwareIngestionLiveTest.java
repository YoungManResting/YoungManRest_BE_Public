package com.rest.server.domain.community.crawler;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.community.repository.CommunityPostRepository;

@SpringBootTest(
        properties = {
                "app.tomshardware.enabled=true",
                "app.tomshardware.max-articles=1",
                "app.tomshardware.cron=0 0 0 1 1 *"
        })
@EnabledIfSystemProperty(named = "runLiveImport", matches = "true")
class TomshardwareIngestionLiveTest {

    @Autowired
    private TomshardwareIngestionService ingestionService;

    @Autowired
    private CommunityPostRepository communityPostRepository;

    @Test
    void importsOneTranslatedArticleWithAnS3BackedCdnImage() {
        long before = communityPostRepository.countBySourceUrlIsNotNull();

        ingestionService.importDailyArticles();

        assertThat(communityPostRepository.countBySourceUrlIsNotNull()).isEqualTo(before + 1);
        CommunityPost imported = communityPostRepository.findTop20ByDeletedAtIsNullOrderByCreatedAtDesc().stream()
                .filter(post -> post.getSourceUrl() != null)
                .findFirst()
                .orElseThrow();
        assertThat(imported.getAuthor().getId()).isEqualTo(4L);
        assertThat(imported.getContent().path("content").get(0).path("attrs").path("src").asText())
                .startsWith("https://dev.cdn.");
    }
}
