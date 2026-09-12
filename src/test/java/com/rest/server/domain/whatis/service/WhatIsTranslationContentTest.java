package com.rest.server.domain.whatis.service;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WhatIsTranslationContentTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final WhatIsTranslationContent parser = new WhatIsTranslationContent(mapper);
    private final WhatIsContent.Source reference = new WhatIsContent.Source("Reference", "https://example.org/source");

    @Test
    void replacesCitationsWithIdsButPreservesMarkdownInsideCode() {
        var source = source("\n```md\n[Example](https://example.org/code-only)\n```\n");
        var input = parser.input(source);
        assertThat(input.article().articleMarkdown()).contains("{{cite:S1}}", "[Example](https://example.org/code-only)");
        assertThat(input.article().faqs().getFirst().citationIds()).containsExactly("S1");
    }

    @Test
    void parsesTranslationAndResolvesOnlyInheritedSources() throws Exception {
        var source = source("");
        var result = parser.parse(response("translated-article", generated(source)), source);
        assertThat(result.slug()).isEqualTo("translated-article");
        assertThat(result.content().articleMarkdown()).contains("[Reference](https://example.org/source)");
        assertThat(result.content().references()).containsExactly(reference);
    }

    @Test
    void acceptsLocalizedStructureAndCodeChangesButStillRequiresSafeSlugAndKnownSources() throws Exception {
        var source = source("\n```java\nint x = 1;\n```\n");
        var content = generated(source);
        var localized = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.valueToTree(content);
        localized.put("articleMarkdown", "# Localized\nA concise translation.\n```java\nint x = 2;\n```\n");
        localized.set("faqs", mapper.createArrayNode());
        var result = parser.parse(response("localized-article", localized), source);
        assertThat(result.content().articleMarkdown()).contains("int x = 2");
        assertThat(result.content().faqs()).isEmpty();

        assertThatThrownBy(() -> parser.parse(response("../article", content), source))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("URL");
        localized.put("articleMarkdown", "# Localized\n{{cite:S99}}");
        assertThatThrownBy(() -> parser.parse(response("localized-article", localized), source))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("출처 ID");
    }

    private WhatIsContent source(String code) {
        return new WhatIsContent("Source", "Source", "Description", List.of("keyword"),
                "# Source\n" + "## Section\nA useful explanation with reliable evidence.\n".repeat(100)
                        + "[Reference](https://example.org/source)" + code,
                List.of(new WhatIsContent.Faq("Question?", "Answer.", List.of(reference))), List.of(reference));
    }

    private Object generated(WhatIsContent source) {
        return parser.input(source).article();
    }

    private JsonNode response(String slug, Object content) {
        return mapper.valueToTree(Map.of("status", "completed", "output", List.of(Map.of("type", "message",
                "content", List.of(Map.of("type", "output_text", "text",
                        mapper.valueToTree(Map.of("slug", slug, "content", content)).toString()))))));
    }
}
