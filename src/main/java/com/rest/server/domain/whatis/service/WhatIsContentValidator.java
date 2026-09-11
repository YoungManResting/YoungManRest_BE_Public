package com.rest.server.domain.whatis.service;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.dto.response.WhatIsGeneratedContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WhatIsContentValidator {
    private static final Pattern HTML = Pattern.compile("<[/!]?[A-Za-z][^>]*>");
    private static final Pattern URL = Pattern.compile("https?://\\S+");
    private static final Pattern MARKDOWN_LINK = Pattern.compile("\\[([^]]+)]\\(([^)]+)\\)");
    private static final Pattern CITATION = Pattern.compile("\\{\\{cite:(S[1-9]\\d*)}}");
    private static final Pattern CITATION_ONLY_LINE = Pattern.compile(
            "(?m)^\\s*(?:\\{\\{cite:S[1-9]\\d*}}\\s*)+$");
    private static final Pattern REPEATED_CITATION = Pattern.compile(
            "(\\{\\{cite:(S[1-9]\\d*)}})(?:\\s*\\1)+");

    private final ObjectMapper mapper;

    public List<WhatIsResearchSource> extractResearchSources(JsonNode response) {
        requireCompleted(response);
        var sourcesByUrl = new LinkedHashMap<String, String>();
        for (JsonNode output : response.path("output")) {
            if (!"web_search_call".equals(output.path("type").asText())
                    || !"completed".equals(output.path("status").asText())) continue;
            for (JsonNode source : output.path("action").path("sources")) {
                String url = normalizeSourceUrl(source.path("url").asText());
                if (!isHttps(url)) continue;
                String title = source.path("title").asText().strip();
                String fallbackTitle = URI.create(url).getHost();
                String resolvedTitle = title.isBlank() ? fallbackTitle : title;
                sourcesByUrl.merge(url, resolvedTitle,
                        (existing, candidate) -> existing.equalsIgnoreCase(fallbackTitle) ? candidate : existing);
            }
        }
        require(!sourcesByUrl.isEmpty(), "웹 검색으로 확인된 출처가 없습니다.");
        var catalog = new ArrayList<WhatIsResearchSource>();
        int index = 1;
        for (var source : sourcesByUrl.entrySet()) {
            catalog.add(new WhatIsResearchSource("S" + index++, source.getValue(), source.getKey()));
        }
        return List.copyOf(catalog);
    }

    public String extractResearchBrief(JsonNode response) {
        requireCompleted(response);
        String brief = outputText(response).strip();
        require(validText(brief, 10000), "조사 요약이 비어 있거나 너무 깁니다.");
        return brief;
    }

    public WhatIsContent parseArticle(JsonNode response, List<WhatIsResearchSource> sourceCatalog) throws IOException {
        requireCompleted(response);
        require(sourceCatalog != null && !sourceCatalog.isEmpty(), "조사 출처가 없어 게시글을 발행할 수 없습니다.");
        WhatIsGeneratedContent content = mapper.readValue(outputText(response), WhatIsGeneratedContent.class);
        require(validText(content.title(), 200) && validText(content.metaTitle(), 200)
                && validText(content.metaDescription(), 320), "제목 또는 SEO 필드가 올바르지 않습니다.");
        String markdown = content.articleMarkdown();
        require(markdown != null && markdown.length() >= 8000 && markdown.length() <= 18000,
                "본문 길이가 8,000~18,000자 범위를 벗어났습니다.");
        require(markdown.startsWith("# " + content.title() + "\n")
                && Pattern.compile("^# ", Pattern.MULTILINE).matcher(markdown).results().count() == 1,
                "본문 제목 구조가 올바르지 않습니다.");
        require(Pattern.compile("^## ", Pattern.MULTILINE).matcher(markdown).results().count() >= 5,
                "본문의 설명 구조가 부족합니다.");
        require(!HTML.matcher(markdown).find() && !MARKDOWN_LINK.matcher(markdown).find()
                && !URL.matcher(markdown).find() && !markdown.contains("!["),
                "본문에는 출처 ID 표기만 사용할 수 있습니다.");
        require(!CITATION_ONLY_LINE.matcher(markdown).find() && !REPEATED_CITATION.matcher(markdown).find(),
                "본문 인용은 근거 문장 뒤에 중복 없이 표시해야 합니다.");
        require(content.primaryKeywords() != null && !content.primaryKeywords().isEmpty()
                && content.primaryKeywords().stream().allMatch(s -> validText(s, 100)),
                "핵심 키워드가 올바르지 않습니다.");

        Map<String, WhatIsContent.Source> sourcesById = sourceMap(sourceCatalog);
        var sources = new LinkedHashMap<String, WhatIsContent.Source>();
        String resolvedMarkdown = resolveMarkdownCitations(markdown, sourcesById, sources);
        require(!sources.isEmpty(), "본문에 출처 ID 인용이 없습니다.");
        require(content.faqs() != null && !content.faqs().isEmpty()
                && content.faqs().stream().allMatch(this::validFaq)
                && content.faqs().stream().map(WhatIsGeneratedContent.Faq::question).distinct().count() == content.faqs().size(),
                "FAQ가 비어 있거나 중복됩니다.");

        var faqs = new ArrayList<WhatIsContent.Faq>();
        for (var faq : content.faqs()) {
            var citations = resolveCitationIds(faq.citationIds(), sourcesById, sources);
            faqs.add(new WhatIsContent.Faq(faq.question(), faq.answer(), citations));
        }
        return new WhatIsContent(content.title(), content.metaTitle(), content.metaDescription(),
                content.primaryKeywords(), resolvedMarkdown, List.copyOf(faqs), List.copyOf(sources.values()));
    }

    private String outputText(JsonNode response) {
        StringBuilder text = new StringBuilder();
        for (JsonNode output : response.path("output")) {
            if (!"message".equals(output.path("type").asText())) continue;
            for (JsonNode content : output.path("content")) {
                require(!"refusal".equals(content.path("type").asText()), "요청한 주제로 글을 생성할 수 없습니다.");
                if ("output_text".equals(content.path("type").asText())) text.append(content.path("text").asText());
            }
        }
        require(!text.isEmpty(), "생성된 본문이 없습니다.");
        return text.toString();
    }

    private Map<String, WhatIsContent.Source> sourceMap(List<WhatIsResearchSource> sourceCatalog) {
        var sources = new LinkedHashMap<String, WhatIsContent.Source>();
        for (var source : sourceCatalog) {
            require(source != null && source.id() != null && source.id().matches("S[1-9]\\d*")
                    && validText(source.title(), 500) && isHttps(source.url()), "조사 출처 목록이 올바르지 않습니다.");
            require(sources.putIfAbsent(source.id(), new WhatIsContent.Source(source.title(), source.url())) == null,
                    "조사 출처 ID가 중복됩니다.");
        }
        return sources;
    }

    private String resolveMarkdownCitations(String markdown, Map<String, WhatIsContent.Source> sourcesById,
            Map<String, WhatIsContent.Source> sources) {
        Matcher matcher = CITATION.matcher(markdown);
        StringBuffer resolved = new StringBuffer();
        while (matcher.find()) {
            WhatIsContent.Source source = source(sourcesById, matcher.group(1));
            sources.putIfAbsent(source.url(), source);
            matcher.appendReplacement(resolved, Matcher.quoteReplacement("[" + source.title() + "](" + source.url() + ")"));
        }
        matcher.appendTail(resolved);
        return resolved.toString();
    }

    private List<WhatIsContent.Source> resolveCitationIds(List<String> citationIds,
            Map<String, WhatIsContent.Source> sourcesById, Map<String, WhatIsContent.Source> sources) {
        var citations = new ArrayList<WhatIsContent.Source>();
        for (String citationId : citationIds) {
            WhatIsContent.Source source = source(sourcesById, citationId);
            sources.putIfAbsent(source.url(), source);
            if (citations.stream().noneMatch(existing -> existing.url().equals(source.url()))) citations.add(source);
        }
        return List.copyOf(citations);
    }

    private WhatIsContent.Source source(Map<String, WhatIsContent.Source> sourcesById, String citationId) {
        WhatIsContent.Source source = sourcesById.get(citationId);
        if (source == null) throw new IllegalArgumentException("조사 출처 목록에 없는 인용 ID가 포함되어 있습니다.");
        return source;
    }

    private boolean validFaq(WhatIsGeneratedContent.Faq faq) {
        return faq != null && validText(faq.question(), 300) && validText(faq.answer(), 3000)
                && !HTML.matcher(faq.answer()).find() && !MARKDOWN_LINK.matcher(faq.answer()).find()
                && !URL.matcher(faq.answer()).find() && faq.citationIds() != null && !faq.citationIds().isEmpty()
                && faq.citationIds().size() <= 3;
    }

    private void requireCompleted(JsonNode response) {
        require(response != null && "completed".equals(response.path("status").asText()), "생성이 완료되지 않았습니다.");
    }

    private boolean isHttps(String url) {
        try {
            URI uri = URI.create(url);
            return "https".equals(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private String normalizeSourceUrl(String value) {
        try {
            URI uri = URI.create(value);
            String query = uri.getRawQuery();
            if (query == null) return value;
            String normalizedQuery = Arrays.stream(query.split("&"))
                    .filter(parameter -> {
                        int separator = parameter.indexOf('=');
                        String name = parameter.substring(0, separator >= 0 ? separator : parameter.length());
                        return !name.toLowerCase(Locale.ROOT).startsWith("utm_");
                    })
                    .collect(Collectors.joining("&"));
            StringBuilder normalized = new StringBuilder(uri.getScheme()).append("://")
                    .append(uri.getRawAuthority()).append(uri.getRawPath() == null ? "" : uri.getRawPath());
            if (!normalizedQuery.isBlank()) normalized.append('?').append(normalizedQuery);
            if (uri.getRawFragment() != null) normalized.append('#').append(uri.getRawFragment());
            return normalized.toString();
        } catch (IllegalArgumentException e) {
            return value;
        }
    }

    private boolean validText(String value, int max) {
        return value != null && !value.isBlank() && value.length() <= max;
    }

    private void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
