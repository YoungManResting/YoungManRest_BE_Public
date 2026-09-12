package com.rest.server.domain.whatis.service;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import com.rest.server.domain.admin.service.AdminAccessService;
import com.rest.server.domain.admin.service.AdminDatabaseSchemaService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.entity.*;
import com.rest.server.domain.whatis.repository.*;
import com.rest.server.global.support.DataJpaSupport;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import({AdminAccessService.class, AdminDatabaseSchemaService.class})
class WhatIsTranslationSchemaTest extends DataJpaSupport {
    @Autowired WhatIsArticleRepository articles;
    @Autowired WhatIsArticleTranslationRepository translations;
    @Autowired AdminDatabaseSchemaService schema;

    @Test
    void databaseRejectsEnglishPivotFromDifferentArticle() {
        var first = article("first");
        var second = article("second");
        var english = translations.saveAndFlush(WhatIsArticleTranslation.create(first.getId(), WhatIsTranslationLocale.EN, null, 1));
        assertThatThrownBy(() -> translations.saveAndFlush(WhatIsArticleTranslation.create(
                second.getId(), WhatIsTranslationLocale.DE, english.getId(), 1)))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void administratorErdIncludesTranslationColumnsAndBothRelationships() {
        var user = User.create("translation-schema-admin");
        em.persist(user);
        em.flush();
        em.createNativeQuery("UPDATE users SET is_admin = true WHERE user_id = :id").setParameter("id", user.getId()).executeUpdate();
        em.clear();
        var result = schema.getSchema(user.getId());
        var table = result.tables().stream().filter(t -> t.name().equals("what_is_article_translation")).findFirst().orElseThrow();
        assertThat(table.columns()).anyMatch(c -> c.name().equals("requested_source_version"))
                .anyMatch(c -> c.name().equals("content_updated_at"));
        assertThat(result.foreignKeys()).anyMatch(fk -> fk.sourceTable().equals(table.name())
                        && fk.sourceColumn().equals("article_id") && fk.targetTable().equals("what_is_article"))
                .anyMatch(fk -> fk.sourceTable().equals(table.name()) && fk.sourceColumn().equals("source_translation_id")
                        && fk.targetTable().equals(table.name()) && fk.targetColumn().equals("id"));
    }

    private WhatIsArticle article(String slug) {
        var article = WhatIsArticle.create("Schema", null);
        article.publish(new WhatIsContent("Title", "Title", "Description", List.of(), "# Title", List.of(), List.of()), slug);
        return articles.saveAndFlush(article);
    }
}
