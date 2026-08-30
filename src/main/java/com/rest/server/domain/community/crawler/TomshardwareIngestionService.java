package com.rest.server.domain.community.crawler;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.community.service.CommunityImageService;
import com.rest.server.domain.community.service.CommunityPostService;
import com.rest.server.domain.community.service.CommunityPostSeoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TomshardwareIngestionService {

    private static final Logger log = LoggerFactory.getLogger(TomshardwareIngestionService.class);
    private static final List<String> CATEGORY_ORDER = List.of(
            "Artificial Intelligence", "Big Tech", "Cybersecurity", "Data Centers");

    private final TomshardwareProperties properties;
    private final TomshardwareArticleCrawler articleCrawler;
    private final TomshardwareTranslationClient translationClient;
    private final CommunityPostRepository communityPostRepository;
    private final CommunityImageService communityImageService;
    private final CommunityPostService communityPostService;
    private final CommunityPostSeoService communityPostSeoService;
    private final ObjectMapper objectMapper;

    @Scheduled(cron = "${app.tomshardware.cron}", zone = "${app.business-time-zone}")
    public void importDailyArticles() {
        if (!properties.isEnabled()) {
            return;
        }
        int imported = 0;
        for (TomshardwareArticleCrawler.ArticleCandidate candidate : evenlyDistributedCandidates()) {
            if (imported >= properties.getMaxArticles()) {
                break;
            }
            if (candidate.premium() || communityPostRepository.existsBySourceUrl(candidate.url())) {
                continue;
            }
            try {
                TomshardwareArticleCrawler.CrawledArticle article = articleCrawler.crawl(candidate);
                TomshardwareTranslationClient.TranslatedArticle translated = translationClient.translate(article);
                String imageUrl = communityImageService.copyTomshardwareImage(
                        properties.getPublisherUserId(), article.imageUrl());
                Long postId = communityPostService.createImportedPost(
                        properties.getPublisherUserId(),
                        translated.title(),
                        content(imageUrl, translated.paragraphs()),
                        article.sourceUrl());
                communityPostSeoService.generateAndSave(postId);
                imported++;
            } catch (DataIntegrityViolationException exception) {
                log.info("Tom's Hardware article was already imported: {}", candidate.url());
            } catch (RuntimeException exception) {
                log.warn("Tom's Hardware article import failed: {}", candidate.url(), exception);
            }
        }
        log.info("Tom's Hardware daily import completed with {} articles", imported);
    }

    private List<TomshardwareArticleCrawler.ArticleCandidate> evenlyDistributedCandidates() {
        Map<String, List<TomshardwareArticleCrawler.ArticleCandidate>> byCategory = new LinkedHashMap<>();
        CATEGORY_ORDER.forEach(category -> byCategory.put(category, new ArrayList<>()));
        for (TomshardwareArticleCrawler.ArticleCandidate candidate : articleCrawler.findLatestCandidates()) {
            if (!candidate.premium() && !communityPostRepository.existsBySourceUrl(candidate.url())) {
                byCategory.get(candidate.category()).add(candidate);
            }
        }
        byCategory.values().forEach(candidates -> candidates.sort(
                Comparator.comparing(TomshardwareArticleCrawler.ArticleCandidate::publishedAt).reversed()));

        List<TomshardwareArticleCrawler.ArticleCandidate> selected = new ArrayList<>();
        while (selected.size() < properties.getMaxArticles()) {
            boolean added = false;
            for (String category : CATEGORY_ORDER) {
                List<TomshardwareArticleCrawler.ArticleCandidate> candidates = byCategory.get(category);
                if (!candidates.isEmpty() && selected.size() < properties.getMaxArticles()) {
                    selected.add(candidates.removeFirst());
                    added = true;
                }
            }
            if (!added) {
                return selected;
            }
        }
        return selected;
    }

    private ObjectNode content(String imageUrl, List<String> paragraphs) {
        ObjectNode document = objectMapper.createObjectNode();
        document.put("type", "doc");
        ArrayNode content = document.putArray("content");
        ObjectNode image = content.addObject();
        image.put("type", "image");
        image.putObject("attrs").put("src", imageUrl).put("alt", "").putNull("title");
        for (String paragraph : paragraphs) {
            ObjectNode node = content.addObject();
            node.put("type", "paragraph");
            node.putArray("content").addObject().put("type", "text").put("text", paragraph);
        }
        return document;
    }
}
