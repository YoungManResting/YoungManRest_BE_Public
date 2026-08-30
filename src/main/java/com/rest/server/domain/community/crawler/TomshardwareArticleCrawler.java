package com.rest.server.domain.community.crawler;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

@Component
public class TomshardwareArticleCrawler {

    private static final String TECH_INDUSTRY_URL = "https://www.tomshardware.com/tech-industry";
    private static final Set<String> TARGET_CATEGORIES = Set.of(
            "Artificial Intelligence",
            "Big Tech",
            "Cybersecurity",
            "Data Centers");
    private static final String USER_AGENT = "YoungManRestNewsBot/1.0 (+https://쉬었음.com)";

    public List<ArticleCandidate> findLatestCandidates() {
        LinkedHashMap<String, ArticleCandidate> candidates = new LinkedHashMap<>();
        findCandidates(get(TECH_INDUSTRY_URL)).forEach(candidate -> candidates.putIfAbsent(candidate.url(), candidate));
        return candidates.values().stream()
                .sorted(Comparator.comparing(ArticleCandidate::publishedAt).reversed())
                .toList();
    }

    List<ArticleCandidate> findCandidates(Document document) {
        LinkedHashMap<String, ArticleCandidate> candidates = new LinkedHashMap<>();
        for (Element heading : document.select("h2")) {
            if (!TARGET_CATEGORIES.contains(heading.text().trim())) {
                continue;
            }
            Element section = heading.closest(".widget");
            if (section == null) {
                continue;
            }
            for (Element link : section.select("a[href]")) {
                String url = articleUrl(link.absUrl("href"));
                if (url != null) {
                    candidates.putIfAbsent(url, new ArticleCandidate(
                            url, heading.text().trim(), containsPremiumLabel(link), publishedAt(link)));
                }
            }
        }
        return new ArrayList<>(candidates.values());
    }

    public CrawledArticle crawl(ArticleCandidate candidate) {
        return extract(candidate, get(candidate.url()));
    }

    CrawledArticle extract(ArticleCandidate candidate, Document document) {
        String title = document.select("h1").text().trim();
        String imageUrl = document.select("meta[property=og:image]").attr("content").trim();
        List<String> paragraphs = document.select("#article-body > p").eachText().stream()
                .map(String::trim)
                .filter(paragraph -> !paragraph.isBlank())
                .filter(paragraph -> !paragraph.startsWith("Follow Tom's Hardware on Google News"))
                .toList();
        if (title.isBlank() || imageUrl.isBlank() || paragraphs.isEmpty()) {
            throw new IllegalStateException("Tom's Hardware article did not contain the required content");
        }
        return new CrawledArticle(candidate.url(), title, imageUrl, paragraphs);
    }

    private Document get(String url) {
        try {
            return Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .referrer(TECH_INDUSTRY_URL)
                    .timeout(20_000)
                    .get();
        } catch (IOException exception) {
            throw new IllegalStateException("Tom's Hardware request failed", exception);
        }
    }

    private String articleUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        URI uri = URI.create(url);
        if (!"www.tomshardware.com".equals(uri.getHost())
                || !uri.getPath().startsWith("/tech-industry/")
                || uri.getPath().split("/").length < 4) {
            return null;
        }
        return URI.create(uri.getScheme() + "://" + uri.getHost() + uri.getPath()).toString();
    }

    private boolean containsPremiumLabel(Element link) {
        Element card = link.closest("article, li, [class*=listingResult], [class*=newsItem]");
        return (card == null ? link.parent() : card).text().contains("Premium");
    }

    private Instant publishedAt(Element link) {
        Element time = link.selectFirst("time[datetime]");
        if (time == null) {
            return Instant.EPOCH;
        }
        try {
            return Instant.parse(time.attr("datetime"));
        } catch (RuntimeException exception) {
            return Instant.EPOCH;
        }
    }

    public record ArticleCandidate(String url, String category, boolean premium, Instant publishedAt) {
    }

    public record CrawledArticle(String sourceUrl, String title, String imageUrl, List<String> paragraphs) {
    }
}
