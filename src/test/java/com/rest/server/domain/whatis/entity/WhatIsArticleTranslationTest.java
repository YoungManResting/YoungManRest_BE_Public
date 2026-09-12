package com.rest.server.domain.whatis.entity;

import java.util.List;
import org.junit.jupiter.api.Test;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WhatIsArticleTranslationTest {
    @Test
    void requiresEnglishPivotForEveryDownstreamLocale() {
        for (var locale : WhatIsTranslationLocale.values()) {
            if (locale == WhatIsTranslationLocale.EN) continue;
            assertThatThrownBy(() -> WhatIsArticleTranslation.create(1L, locale, null, 1))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThat(WhatIsArticleTranslation.create(1L, locale, 2L, 1).getSourceLocale()).isEqualTo("en");
        }
        assertThatThrownBy(() -> WhatIsArticleTranslation.create(1L, WhatIsTranslationLocale.EN, 2L, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void regenerationFailurePreservesPublicContentAndPublishedSourceVersion() {
        var translation = WhatIsArticleTranslation.create(1L, WhatIsTranslationLocale.DE, 2L, 1);
        translation.start();
        translation.publish(content("Erste Version"), "erste-version");
        var publicTime = translation.getContentUpdatedAt();
        translation.schedule(2);
        translation.start();
        translation.fail("Fehler");
        assertThat(translation.getTitle()).isEqualTo("Erste Version");
        assertThat(translation.getSourceContentVersion()).isEqualTo(1);
        assertThat(translation.getRequestedSourceVersion()).isEqualTo(2);
        assertThat(translation.getPublishedAt()).isNotNull();
        assertThat(translation.getContentUpdatedAt()).isEqualTo(publicTime);
    }

    @Test
    void retryInvalidatesOldAttemptAndSuccessfulReplacementKeepsSlugAndFirstPublication() {
        var translation = WhatIsArticleTranslation.create(1L, WhatIsTranslationLocale.EN, null, 1);
        translation.start();
        var attempt = translation.getAttemptId();
        translation.publish(content("First"), "first");
        var firstPublication = translation.getPublishedAt();
        translation.schedule(2);
        translation.start();
        assertThat(translation.matches(attempt)).isFalse();
        assertThat(translation.matches(translation.getAttemptId())).isTrue();
        translation.publish(content("Second"), "second");
        assertThat(translation.getSlug()).isEqualTo("first");
        assertThat(translation.getPublishedAt()).isEqualTo(firstPublication);
        assertThat(translation.getContentVersion()).isEqualTo(2);
        assertThat(translation.getSourceContentVersion()).isEqualTo(2);
    }

    private WhatIsContent content(String title) {
        return new WhatIsContent(title, title, "Description", List.of("keyword"), "# " + title,
                List.of(), List.of());
    }
}
