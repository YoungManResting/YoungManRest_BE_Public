package com.rest.server.domain.whatis.service;

import java.io.IOException;
import java.net.URI;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WhatIsContentValidator {
    private final ObjectMapper mapper;
    private static final Pattern LINKS = Pattern.compile("\\[([^\\]]+)\\]\\((https://[^\\s)]+)\\)");
    private static final Pattern HTML = Pattern.compile("<[/!]?[A-Za-z][^>]*>");
    private static final Pattern URL = Pattern.compile("https?://\\S+");

    public WhatIsContent parse(JsonNode response) throws IOException {
        require(response != null && "completed".equals(response.path("status").asText()), "생성이 완료되지 않았습니다.");
        boolean searched = false;
        StringBuilder text = new StringBuilder();
        Set<String> verified = new HashSet<>();
        for (JsonNode output : response.path("output")) {
            if ("web_search_call".equals(output.path("type").asText())
                    && "completed".equals(output.path("status").asText())) {
                searched = true;
                for (JsonNode source : output.path("action").path("sources")) {
                    verified.add(source.path("url").asText());
                }
            }
            if ("message".equals(output.path("type").asText())) {
                for (JsonNode content : output.path("content")) {
                    require(!"refusal".equals(content.path("type").asText()), "요청한 주제로 글을 생성할 수 없습니다.");
                    if ("output_text".equals(content.path("type").asText())) {
                        text.append(content.path("text").asText());
                        for (JsonNode citation : content.path("annotations")) {
                            if ("url_citation".equals(citation.path("type").asText())) {
                                verified.add(citation.path("url").asText());
                            }
                        }
                    }
                }
            }
        }
        require(searched && !verified.isEmpty(), "웹 검색 근거가 없어 발행하지 않았습니다.");
        WhatIsContent content = mapper.readValue(text.toString(), WhatIsContent.class);
        // Metadata titles are plain text; tolerate a model copying the Markdown H1 marker.
        if (content.title() != null && content.title().startsWith("# ")) {
            content = new WhatIsContent(content.title().substring(2).strip(), content.metaTitle(),
                    content.metaDescription(), content.primaryKeywords(), content.articleMarkdown(),
                    content.faqs(), content.references());
        }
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
        require(!HTML.matcher(markdown).find() && !markdown.contains("!["),
                "허용하지 않는 HTML 또는 이미지가 포함되어 있습니다.");
        require(content.primaryKeywords() != null && !content.primaryKeywords().isEmpty()
                && content.primaryKeywords().stream().allMatch(s -> validText(s, 100)),
                "핵심 키워드가 올바르지 않습니다.");
        require(content.faqs() != null && !content.faqs().isEmpty()
                && content.faqs().stream().allMatch(this::validFaq)
                && content.faqs().stream().map(WhatIsContent.Faq::question).distinct().count() == content.faqs().size(),
                "FAQ가 비어 있거나 중복됩니다.");
        require(content.references() != null && !content.references().isEmpty(), "출처가 없습니다.");
        var references = new LinkedHashMap<String, WhatIsContent.Source>();
        for (var source : content.references()) {
            require(validText(source.title(), 500) && isHttps(source.url()) && verified.contains(source.url()),
                    "검색으로 확인되지 않은 출처가 포함되어 있습니다.");
            references.putIfAbsent(source.url(), source);
        }
        for (var faq : content.faqs()) {
            for (var citation : faq.citations()) {
                require(validText(citation.title(), 500) && isHttps(citation.url()) && verified.contains(citation.url()),
                        "FAQ에 검색으로 확인되지 않은 출처가 포함되어 있습니다.");
                references.putIfAbsent(citation.url(), citation);
            }
        }
        var links = LINKS.matcher(markdown);
        int count = 0;
        while (links.find()) {
            String url = links.group(2);
            // OpenAI annotations may add tracked citation URLs not repeated in model JSON references.
            require(isHttps(url) && verified.contains(url), "본문에 검색으로 확인되지 않은 인용이 있습니다.");
            references.putIfAbsent(url, new WhatIsContent.Source(links.group(1), url));
            count++;
        }
        require(count > 0, "본문에 클릭 가능한 출처 인용이 없습니다.");
        return new WhatIsContent(content.title(), content.metaTitle(), content.metaDescription(),
                content.primaryKeywords(), markdown, content.faqs(), List.copyOf(references.values()));
    }

    private boolean isHttps(String url) {
        try {
            URI uri = URI.create(url);
            return "https".equals(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private boolean validFaq(WhatIsContent.Faq faq) {
        return faq != null && validText(faq.question(), 300) && validText(faq.answer(), 3000)
                && !LINKS.matcher(faq.answer()).find() && !HTML.matcher(faq.answer()).find()
                && !URL.matcher(faq.answer()).find() && faq.citations() != null && !faq.citations().isEmpty()
                && faq.citations().size() <= 3;
    }

    private boolean validText(String value, int max) {
        return value != null && !value.isBlank() && value.length() <= max;
    }

    private void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
