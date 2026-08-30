package com.rest.server.domain.community.crawler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.time.Instant;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.community.service.CommunityImageService;
import com.rest.server.domain.community.service.CommunityPostService;
import com.rest.server.domain.community.service.CommunityPostSeoService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

class TomshardwareIngestionServiceTest {

    @Test
    void importsAtMostTenArticlesWithTheConfiguredPublisher() {
        TomshardwareProperties properties = new TomshardwareProperties();
        properties.setEnabled(true);
        properties.setMaxArticles(10);
        properties.setPublisherUserId(4L);
        TomshardwareArticleCrawler crawler = mock(TomshardwareArticleCrawler.class);
        TomshardwareTranslationClient translator = mock(TomshardwareTranslationClient.class);
        CommunityPostRepository postRepository = mock(CommunityPostRepository.class);
        CommunityImageService imageService = mock(CommunityImageService.class);
        CommunityPostService postService = mock(CommunityPostService.class);
        CommunityPostSeoService seoService = mock(CommunityPostSeoService.class);
        TomshardwareIngestionService service = new TomshardwareIngestionService(
                properties, crawler, translator, postRepository, imageService, postService, seoService, new ObjectMapper());
        List<TomshardwareArticleCrawler.ArticleCandidate> candidates = IntStream.range(0, 11)
                .mapToObj(index -> new TomshardwareArticleCrawler.ArticleCandidate(
                        "https://www.tomshardware.com/tech-industry/artificial-intelligence/article-" + index,
                        "Artificial Intelligence",
                        false,
                        Instant.EPOCH))
                .toList();
        when(crawler.findLatestCandidates()).thenReturn(candidates);
        when(postRepository.existsBySourceUrl(any())).thenReturn(false);
        when(crawler.crawl(any())).thenAnswer(invocation -> {
            TomshardwareArticleCrawler.ArticleCandidate candidate = invocation.getArgument(0);
            return new TomshardwareArticleCrawler.CrawledArticle(
                    candidate.url(), "Original title", "https://images.example/article.jpg", List.of("Original body"));
        });
        when(translator.translate(any())).thenReturn(
                new TomshardwareTranslationClient.TranslatedArticle("번역 제목", List.of("번역 본문")));
        when(imageService.copyTomshardwareImage(anyLong(), any())).thenReturn("https://cdn.example/article.jpg");

        service.importDailyArticles();

        verify(postService, times(10)).createImportedPost(eq(4L), eq("번역 제목"), any(), any());
        verify(seoService, times(10)).generateAndSave(anyLong());
        verify(postService, never()).createImportedPost(anyLong(), any(), any(), eq(candidates.get(10).url()));
    }

    @Test
    void doesNothingWhenTheCrawlerIsDisabled() {
        TomshardwareProperties properties = new TomshardwareProperties();
        properties.setEnabled(false);
        TomshardwareArticleCrawler crawler = mock(TomshardwareArticleCrawler.class);
        TomshardwareIngestionService service = new TomshardwareIngestionService(
                properties,
                crawler,
                mock(TomshardwareTranslationClient.class),
                mock(CommunityPostRepository.class),
                mock(CommunityImageService.class),
                mock(CommunityPostService.class),
                mock(CommunityPostSeoService.class),
                new ObjectMapper());

        service.importDailyArticles();

        verify(crawler, never()).findLatestCandidates();
    }

    @Test
    void distributesTenImportsAcrossTheFourCategories() {
        TomshardwareProperties properties = new TomshardwareProperties();
        properties.setEnabled(true);
        properties.setMaxArticles(10);
        properties.setPublisherUserId(4L);
        TomshardwareArticleCrawler crawler = mock(TomshardwareArticleCrawler.class);
        TomshardwareTranslationClient translator = mock(TomshardwareTranslationClient.class);
        CommunityPostRepository postRepository = mock(CommunityPostRepository.class);
        CommunityImageService imageService = mock(CommunityImageService.class);
        CommunityPostService postService = mock(CommunityPostService.class);
        CommunityPostSeoService seoService = mock(CommunityPostSeoService.class);
        TomshardwareIngestionService service = new TomshardwareIngestionService(
                properties, crawler, translator, postRepository, imageService, postService, seoService, new ObjectMapper());
        List<String> categories = List.of("Artificial Intelligence", "Big Tech", "Cybersecurity", "Data Centers");
        List<TomshardwareArticleCrawler.ArticleCandidate> candidates = categories.stream()
                .flatMap(category -> IntStream.range(0, 3).mapToObj(index ->
                        new TomshardwareArticleCrawler.ArticleCandidate(
                                "https://www.tomshardware.com/tech-industry/" + category.replace(" ", "-") + "/" + index,
                                category,
                                false,
                                Instant.EPOCH)))
                .toList();
        when(crawler.findLatestCandidates()).thenReturn(candidates);
        when(postRepository.existsBySourceUrl(any())).thenReturn(false);
        when(crawler.crawl(any())).thenAnswer(invocation -> {
            TomshardwareArticleCrawler.ArticleCandidate candidate = invocation.getArgument(0);
            return new TomshardwareArticleCrawler.CrawledArticle(
                    candidate.url(), "Original", "https://images.example/article.jpg", List.of("Body"));
        });
        when(translator.translate(any())).thenReturn(new TomshardwareTranslationClient.TranslatedArticle("번역", List.of("본문")));
        when(imageService.copyTomshardwareImage(anyLong(), any())).thenReturn("https://cdn.example/article.jpg");

        service.importDailyArticles();

        ArgumentCaptor<String> sourceUrls = ArgumentCaptor.forClass(String.class);
        verify(postService, times(10)).createImportedPost(anyLong(), any(), any(), sourceUrls.capture());
        verify(seoService, times(10)).generateAndSave(anyLong());
        assertThat(sourceUrls.getAllValues().stream().filter(url -> url.contains("Artificial-Intelligence")).count()).isEqualTo(3);
        assertThat(sourceUrls.getAllValues().stream().filter(url -> url.contains("Big-Tech")).count()).isEqualTo(3);
        assertThat(sourceUrls.getAllValues().stream().filter(url -> url.contains("Cybersecurity")).count()).isEqualTo(2);
        assertThat(sourceUrls.getAllValues().stream().filter(url -> url.contains("Data-Centers")).count()).isEqualTo(2);
    }
}
