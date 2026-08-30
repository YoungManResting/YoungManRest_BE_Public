package com.rest.server.domain.community.crawler;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

class TomshardwareArticleCrawlerTest {

    private final TomshardwareArticleCrawler crawler = new TomshardwareArticleCrawler();

    @Test
    void findsOnlyTargetCategoryArticlesAndSkipsPremiumCandidates() {
        List<TomshardwareArticleCrawler.ArticleCandidate> candidates = crawler.findCandidates(Jsoup.parse("""
                <div class="widget"><h2>Artificial Intelligence</h2>
                <li><a href="https://www.tomshardware.com/tech-industry/artificial-intelligence/ai-story">AI story<time datetime="2026-08-30T00:00:00Z"></time></a></li></div>
                <div class="widget"><h2>Big Tech</h2>
                <li>Premium <a href="https://www.tomshardware.com/tech-industry/big-tech/big-tech-story">Big Tech story<time datetime="2026-08-29T00:00:00Z"></time></a></li></div>
                <div class="widget"><h2>Cryptocurrency</h2>
                <li><a href="https://www.tomshardware.com/tech-industry/cryptocurrency/crypto-story">Crypto story</a></li></div>
                """, "https://www.tomshardware.com/tech-industry"));

        assertThat(candidates).containsExactly(
                new TomshardwareArticleCrawler.ArticleCandidate(
                        "https://www.tomshardware.com/tech-industry/artificial-intelligence/ai-story", "Artificial Intelligence", false,
                        Instant.parse("2026-08-30T00:00:00Z")),
                new TomshardwareArticleCrawler.ArticleCandidate(
                        "https://www.tomshardware.com/tech-industry/big-tech/big-tech-story", "Big Tech", true,
                        Instant.parse("2026-08-29T00:00:00Z")));
    }

    @Test
    void extractsTitleImageAndDirectBodyParagraphs() {
        TomshardwareArticleCrawler.CrawledArticle article = crawler.extract(
                new TomshardwareArticleCrawler.ArticleCandidate(
                        "https://www.tomshardware.com/tech-industry/artificial-intelligence/story", "Artificial Intelligence", false, Instant.EPOCH),
                Jsoup.parse("""
                        <h1>Original title</h1>
                        <meta property="og:image" content="https://images.example/story.jpg">
                        <div id="article-body">
                          <p>First paragraph</p>
                          <div><p>Nested paragraph</p></div>
                          <p>Follow Tom's Hardware on Google News for more.</p>
                          <p>Second paragraph</p>
                        </div>
                        """));

        assertThat(article.title()).isEqualTo("Original title");
        assertThat(article.imageUrl()).isEqualTo("https://images.example/story.jpg");
        assertThat(article.paragraphs()).containsExactly("First paragraph", "Second paragraph");
    }
}
