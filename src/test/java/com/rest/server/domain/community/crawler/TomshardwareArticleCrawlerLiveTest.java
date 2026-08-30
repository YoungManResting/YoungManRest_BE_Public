package com.rest.server.domain.community.crawler;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@EnabledIfSystemProperty(named = "runLiveCrawler", matches = "true")
class TomshardwareArticleCrawlerLiveTest {

    private final TomshardwareArticleCrawler crawler = new TomshardwareArticleCrawler();

    @Test
    void findsAndExtractsARealArticle() {
        TomshardwareArticleCrawler.ArticleCandidate candidate = crawler.findLatestCandidates().stream()
                .filter(article -> !article.premium())
                .findFirst()
                .orElseThrow();

        TomshardwareArticleCrawler.CrawledArticle article = crawler.crawl(candidate);

        assertThat(article.title()).isNotBlank();
        assertThat(article.imageUrl()).startsWith("http");
        assertThat(article.paragraphs()).isNotEmpty();
    }
}
