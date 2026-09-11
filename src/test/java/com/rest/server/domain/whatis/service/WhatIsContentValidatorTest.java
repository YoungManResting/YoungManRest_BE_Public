package com.rest.server.domain.whatis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsGeneratedContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;

class WhatIsContentValidatorTest {
    private static final String SOURCE = "https://example.org/research";
    private final ObjectMapper mapper = new ObjectMapper();
    private final WhatIsContentValidator validator = new WhatIsContentValidator(mapper);

    @Test
    void extractsOnlyWebSearchSourcesIntoServerIssuedIds() throws Exception {
        var catalog = validator.extractResearchSources(researchResponse());

        assertThat(catalog).containsExactly(new WhatIsResearchSource("S1", "연구 근거", SOURCE));
    }

    @Test
    void removesTrackingParametersAndDeduplicatesResearchSources() throws Exception {
        JsonNode response = mapper.readTree("""
                {"status":"completed","output":[{"type":"web_search_call","status":"completed",
                "action":{"sources":[
                  {"title":"example.org","url":"https://example.org/research?utm_source=openai"},
                  {"title":"연구 근거","url":"https://example.org/research"}
                ]}}]}
                """);

        assertThat(validator.extractResearchSources(response))
                .containsExactly(new WhatIsResearchSource("S1", "연구 근거", SOURCE));
    }

    @Test
    void extractsOnlyResearchTextForTheArticleRequest() throws Exception {
        JsonNode response = mapper.readTree("""
                {"status":"completed","output":[
                  {"type":"web_search_call","status":"completed","action":{"sources":[]}},
                  {"type":"message","content":[{"type":"output_text","text":"  핵심 조사 결과  "}]}
                ]}
                """);

        assertThat(validator.extractResearchBrief(response)).isEqualTo("핵심 조사 결과");
    }

    @Test
    void resolvesOnlyCatalogCitationIdsIntoPublishedLinks() throws Exception {
        var result = validator.parseArticle(articleResponse(article("S1")), catalog());

        assertThat(result.articleMarkdown()).contains("[연구 근거](https://example.org/research)");
        assertThat(result.faqs().getFirst().citations()).extracting(source -> source.url()).containsExactly(SOURCE);
        assertThat(result.references()).extracting(source -> source.url()).containsExactly(SOURCE);
    }

    @Test
    void rejectsCitationIdOutsideResearchCatalog() throws Exception {
        assertThatThrownBy(() -> validator.parseArticle(articleResponse(article("S2")), catalog()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("없는 인용 ID");
    }

    @Test
    void rejectsRawUrlInGeneratedArticle() throws Exception {
        var article = article("S1");
        var generated = new WhatIsGeneratedContent(article.title(), article.metaTitle(), article.metaDescription(),
                article.primaryKeywords(), article.articleMarkdown() + " https://example.org/invented",
                article.faqs());

        assertThatThrownBy(() -> validator.parseArticle(articleResponse(generated), catalog()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("출처 ID");
    }

    @Test
    void rejectsCitationOnlyLines() throws Exception {
        var article = article("S1");
        var generated = new WhatIsGeneratedContent(article.title(), article.metaTitle(), article.metaDescription(),
                article.primaryKeywords(), article.articleMarkdown() + "\n{{cite:S1}}\n", article.faqs());

        assertThatThrownBy(() -> validator.parseArticle(articleResponse(generated), catalog()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("근거 문장 뒤");
    }

    private WhatIsGeneratedContent article(String citationId) {
        StringBuilder markdown = new StringBuilder("# AI 역량검사는 무엇을 평가하나요?\n\n");
        for (int i = 0; i < 10; i++) {
            markdown.append("## 평가 영역 ").append(i).append("는 무엇인가요?\n\n")
                    .append("지원자의 행동을 관찰하며 점수의 해석에는 맥락이 필요합니다. ".repeat(30))
                    .append("{{cite:").append(citationId).append("}}\n\n");
        }
        return new WhatIsGeneratedContent("AI 역량검사는 무엇을 평가하나요?", "AI 역량검사 평가 기준",
                "평가 영역과 준비 방법을 설명합니다.", List.of("AI 역량검사", "평가", "준비"), markdown.toString(),
                List.of(new WhatIsGeneratedContent.Faq("무엇을 평가하나요?", "여러 영역을 평가합니다.", List.of(citationId))));
    }

    private List<WhatIsResearchSource> catalog() {
        return List.of(new WhatIsResearchSource("S1", "연구 근거", SOURCE));
    }

    private JsonNode researchResponse() throws Exception {
        return mapper.readTree("""
                {"status":"completed","output":[{"type":"web_search_call","status":"completed",
                "action":{"sources":[{"title":"연구 근거","url":"https://example.org/research"}]}}]}
                """);
    }

    private JsonNode articleResponse(WhatIsGeneratedContent content) throws Exception {
        return mapper.readTree(mapper.writeValueAsString(java.util.Map.of("status", "completed", "output", List.of(
                java.util.Map.of("type", "message", "content", List.of(java.util.Map.of(
                        "type", "output_text", "text", mapper.writeValueAsString(content))))))));
    }
}
