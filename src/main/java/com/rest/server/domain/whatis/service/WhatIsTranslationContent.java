package com.rest.server.domain.whatis.service;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.dto.response.WhatIsGeneratedContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WhatIsTranslationContent {
    private final ObjectMapper mapper;
    private static final Pattern LINK = Pattern.compile("\\[([^]]+)]\\((https://[^\\s)]+)\\)");
    private static final Pattern CODE = Pattern.compile("(?ms)^(`{3,}|~{3,})[^\\n]*\\n.*?^\\1[ \\t]*(?:\\n|$)");
    private static final Pattern CITATION = Pattern.compile("\\{\\{cite:(S[1-9]\\d*)}}");

    public Input input(WhatIsContent source) {
        var ids = new LinkedHashMap<String, String>();
        var catalog = new ArrayList<WhatIsResearchSource>();
        for (var reference : source.references()) {
            if (ids.containsKey(reference.url())) continue;
            String id = "S" + (ids.size() + 1);
            ids.put(reference.url(), id);
            catalog.add(new WhatIsResearchSource(id, reference.title(), reference.url()));
        }
        var markdown = new StringBuilder();
        var fences = CODE.matcher(source.articleMarkdown());
        int offset = 0;
        while (fences.find()) {
            markdown.append(replaceLinks(source.articleMarkdown().substring(offset, fences.start()), ids));
            markdown.append(fences.group());
            offset = fences.end();
        }
        markdown.append(replaceLinks(source.articleMarkdown().substring(offset), ids));
        var faqs = source.faqs().stream().map(faq -> new WhatIsGeneratedContent.Faq(faq.question(), faq.answer(),
                faq.citations().stream().map(c -> {
                    String id = ids.get(c.url());
                    if (id == null) throw new IllegalArgumentException("FAQ 출처가 원문 목록에 없습니다.");
                    return id;
                }).toList())).toList();
        return new Input(new WhatIsGeneratedContent(source.title(), source.metaTitle(), source.metaDescription(),
                source.primaryKeywords(), markdown.toString(), faqs), List.copyOf(catalog));
    }

    public Result parse(JsonNode response, WhatIsContent source) throws IOException {
        if (response == null || !"completed".equals(response.path("status").asText())) {
            throw new IllegalArgumentException("번역이 완료되지 않았습니다.");
        }
        var text = new StringBuilder();
        for (var output : response.path("output")) {
            if (!"message".equals(output.path("type").asText())) continue;
            for (var part : output.path("content")) {
                if ("refusal".equals(part.path("type").asText())) throw new IllegalArgumentException("번역 요청이 거절되었습니다.");
                if ("output_text".equals(part.path("type").asText())) text.append(part.path("text").asText());
            }
        }
        var result = mapper.readTree(text.toString());
        String slug = Normalizer.normalize(result.path("slug").asText(), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        if (slug.length() > 240 || !slug.matches("[\\p{L}\\p{N}\\p{M}]+(?:-[\\p{L}\\p{N}\\p{M}]+)*")) {
            throw new IllegalArgumentException("번역 URL이 올바르지 않습니다.");
        }
        var input = input(source);
        var generated = mapper.treeToValue(result.path("content"), WhatIsGeneratedContent.class);
        require(generated != null && text(generated.title()) && text(generated.metaTitle())
                && text(generated.metaDescription()) && text(generated.articleMarkdown())
                && generated.primaryKeywords() != null && generated.faqs() != null,
                "번역 결과의 필수 필드가 없습니다.");
        var sourcesById = new LinkedHashMap<String, WhatIsContent.Source>();
        input.sourceCatalog().forEach(item -> sourcesById.put(item.id(),
                new WhatIsContent.Source(item.title(), item.url())));
        var usedSources = new LinkedHashMap<String, WhatIsContent.Source>();
        String markdown = resolveCitations(generated.articleMarkdown(), sourcesById, usedSources);
        var faqs = new ArrayList<WhatIsContent.Faq>();
        for (var faq : generated.faqs()) {
            require(faq != null && text(faq.question()) && text(faq.answer()) && faq.citationIds() != null,
                    "번역 FAQ의 필수 필드가 없습니다.");
            var citations = faq.citationIds().stream().map(id -> source(id, sourcesById, usedSources)).toList();
            faqs.add(new WhatIsContent.Faq(faq.question(), faq.answer(), citations));
        }
        var content = new WhatIsContent(generated.title(), generated.metaTitle(), generated.metaDescription(),
                generated.primaryKeywords(), markdown, List.copyOf(faqs), List.copyOf(usedSources.values()));
        return new Result(slug, content);
    }

    private String resolveCitations(String markdown, Map<String, WhatIsContent.Source> sourcesById,
            Map<String, WhatIsContent.Source> usedSources) {
        Matcher matcher = CITATION.matcher(markdown);
        StringBuffer resolved = new StringBuffer();
        while (matcher.find()) {
            var source = source(matcher.group(1), sourcesById, usedSources);
            matcher.appendReplacement(resolved,
                    Matcher.quoteReplacement("[" + source.title() + "](" + source.url() + ")"));
        }
        matcher.appendTail(resolved);
        return resolved.toString();
    }

    private WhatIsContent.Source source(String id, Map<String, WhatIsContent.Source> sourcesById,
            Map<String, WhatIsContent.Source> usedSources) {
        var source = sourcesById.get(id);
        if (source == null) throw new IllegalArgumentException("번역 결과에 알 수 없는 출처 ID가 있습니다.");
        usedSources.putIfAbsent(source.url(), source);
        return source;
    }

    private String replaceLinks(String text, Map<String, String> ids) {
        return LINK.matcher(text).replaceAll(match -> {
            String id = ids.get(match.group(2));
            if (id == null) throw new IllegalArgumentException("검증된 출처가 아닌 링크가 원문에 있습니다.");
            return "{{cite:" + id + "}}";
        });
    }

    private boolean text(String value) {
        return value != null && !value.isBlank();
    }

    private void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }

    public record Input(WhatIsGeneratedContent article, List<WhatIsResearchSource> sourceCatalog) {}
    public record Result(String slug, WhatIsContent content) {}
}
