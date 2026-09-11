package com.rest.server.domain.whatis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;

class WhatIsContentValidatorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final WhatIsContentValidator validator = new WhatIsContentValidator(mapper);
    private static final String SOURCE = "https://example.org/research";

    @Test
    void acceptsResearchedArticleWithIndependentTitle() throws Exception {
        WhatIsContent result = validator.parse(response(true, article(), SOURCE));
        assertThat(result.title()).isEqualTo("AI 역량검사는 무엇을 평가하나요?");
        assertThat(result.faqs()).hasSize(3);
    }

    @Test
    void normalizesHeadingMarkerCopiedIntoMetadataTitle() throws Exception {
        var response = response(true, article(), SOURCE);
        var output = (com.fasterxml.jackson.databind.node.ObjectNode) response.path("output").get(1).path("content").get(0);
        var content = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(output.path("text").asText());
        content.put("title", "# AI 역량검사는 무엇을 평가하나요?");
        output.put("text", mapper.writeValueAsString(content));
        assertThat(validator.parse(response).title()).isEqualTo("AI 역량검사는 무엇을 평가하나요?");
    }

    @Test
    void includesVerifiedAnnotationCitationMissingFromModelReferences() throws Exception {
        String tracked = SOURCE + "?utm_source=openai";
        var response = response(true, article().replace(SOURCE, tracked), SOURCE);
        var output = (com.fasterxml.jackson.databind.node.ObjectNode) response.path("output").get(1).path("content").get(0);
        output.set("annotations", mapper.valueToTree(List.of(Map.of("type", "url_citation", "url", tracked))));
        assertThat(validator.parse(response).references()).extracting(WhatIsContent.Source::url)
                .contains(SOURCE, tracked);
    }

    @Test
    void rejectsUnverifiedInlineCitation() throws Exception {
        var response = response(true, article().replace(SOURCE, "https://example.org/invented"), SOURCE);
        assertThatThrownBy(() -> validator.parse(response)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("확인되지 않은 인용");
    }

    @Test
    void rejectsMissingWebSearchEvenWithReferences() throws Exception {
        assertThatThrownBy(() -> validator.parse(response(false, article(), SOURCE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("웹 검색 근거");
    }

    @Test
    void rejectsUnverifiedReference() throws Exception {
        assertThatThrownBy(() -> validator.parse(response(true, article(), "https://example.org/invented")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("확인되지 않은 출처");
    }

    @Test
    void rejectsTooShortArticle() throws Exception {
        assertThatThrownBy(() -> validator.parse(response(true, "# 짧은 글\n", SOURCE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("본문 길이");
    }

    @Test
    void rejectsRawHtml() throws Exception {
        assertThatThrownBy(() -> validator.parse(response(true, article() + "<script>alert(1)</script>", SOURCE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("HTML");
    }

    @Test
    void rejectsMarkdownLinkInFaqAnswer() throws Exception {
        var response = response(true, article(), SOURCE);
        var output = (com.fasterxml.jackson.databind.node.ObjectNode) response.path("output").get(1).path("content").get(0);
        var content = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(output.path("text").asText());
        ((com.fasterxml.jackson.databind.node.ObjectNode) content.path("faqs").get(0))
                .put("answer", "([연구 근거](https://example.org/research))");
        output.put("text", mapper.writeValueAsString(content));

        assertThatThrownBy(() -> validator.parse(response)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("FAQ");
    }

    private String article() {
        StringBuilder text = new StringBuilder("# AI 역량검사는 무엇을 평가하나요?\n\n");
        for (int i = 0; i < 10; i++) {
            text.append("## 평가 영역 ").append(i).append("는 무엇인가요?\n\n")
                    .append("지원자의 행동을 관찰하며 점수의 해석에는 맥락이 필요합니다. ".repeat(30))
                    .append("\n\n");
        }
        return text.append("[연구 근거](").append(SOURCE).append(")\n").toString();
    }

    private JsonNode response(boolean searched, String article, String reference) throws Exception {
        var content = new WhatIsContent("AI 역량검사는 무엇을 평가하나요?", "AI 역량검사 평가 기준",
                "평가 영역과 준비 방법을 설명합니다.", List.of("AI 역량검사", "평가", "준비"), article,
                List.of(new WhatIsContent.Faq("무엇을 평가하나요?", "여러 영역을 평가합니다.", citations(reference)),
                        new WhatIsContent.Faq("어떻게 준비하나요?", "공식 안내를 확인합니다.", citations(reference)),
                        new WhatIsContent.Faq("점수가 보장되나요?", "보장되지 않습니다.", citations(reference))),
                List.of(new WhatIsContent.Source("연구 근거", reference)));
        var output = mapper.createArrayNode();
        if (searched) output.add(mapper.valueToTree(Map.of("type", "web_search_call", "status", "completed",
                "action", Map.of("sources", List.of(Map.of("url", SOURCE))))));
        output.add(mapper.valueToTree(Map.of("type", "message", "content", List.of(Map.of(
                "type", "output_text", "text", mapper.writeValueAsString(content))))));
        return mapper.createObjectNode().put("status", "completed").set("output", output);
    }

    private List<WhatIsContent.Source> citations(String url) {
        return List.of(new WhatIsContent.Source("연구 근거", url));
    }
}
