package com.rest.server.domain.whatis.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.rest.server.domain.whatis.entity.WhatIsArticleTranslation;
import com.rest.server.domain.whatis.dto.response.WhatIsTranslationSummary;

public interface WhatIsArticleTranslationRepository extends JpaRepository<WhatIsArticleTranslation, Long> {
    Optional<WhatIsArticleTranslation> findByArticleIdAndLocaleAndDeletedAtIsNull(Long articleId, String locale);
    List<WhatIsArticleTranslation> findAllByArticleIdAndDeletedAtIsNullOrderByLocale(Long articleId);
    boolean existsByLocaleAndSlug(String locale, String slug);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from WhatIsArticleTranslation t where t.id = :id and t.deletedAt is null")
    Optional<WhatIsArticleTranslation> findForUpdate(@Param("id") Long id);

    @Query("""
            select t.id from WhatIsArticleTranslation t, WhatIsArticle a
            where t.articleId = a.id and t.deletedAt is null and a.deletedAt is null
            and a.status = com.rest.server.domain.whatis.entity.WhatIsStatus.PUBLISHED
            and t.generationStatus in (com.rest.server.domain.whatis.entity.WhatIsTranslationStatus.PENDING,
                com.rest.server.domain.whatis.entity.WhatIsTranslationStatus.GENERATING)
            order by t.createdAt, t.id
            """)
    List<Long> findWorkIds(Pageable pageable);

    @Query("""
            select t from WhatIsArticleTranslation t, WhatIsArticle a
            where t.articleId = a.id and t.locale = :locale and t.slug = :slug
            and t.publishedAt is not null and t.deletedAt is null and a.deletedAt is null
            and a.status = com.rest.server.domain.whatis.entity.WhatIsStatus.PUBLISHED
            """)
    Optional<WhatIsArticleTranslation> findPublicDetail(@Param("locale") String locale, @Param("slug") String slug);

    @Query("""
            select new com.rest.server.domain.whatis.dto.response.WhatIsTranslationSummary(
                t.articleId, t.slug, t.title, t.metaDescription, t.contentUpdatedAt)
            from WhatIsArticleTranslation t, WhatIsArticle a
            where t.articleId = a.id and t.locale = :locale and t.publishedAt is not null
            and t.deletedAt is null and a.deletedAt is null
            and a.status = com.rest.server.domain.whatis.entity.WhatIsStatus.PUBLISHED
            order by t.publishedAt desc, t.id desc
            """)
    List<WhatIsTranslationSummary> findPublicByLocale(@Param("locale") String locale);

    @Query("""
            select distinct t.locale from WhatIsArticleTranslation t, WhatIsArticle a
            where t.articleId = a.id and t.publishedAt is not null and t.deletedAt is null
            and a.deletedAt is null and a.status = com.rest.server.domain.whatis.entity.WhatIsStatus.PUBLISHED
            """)
    List<String> findPublicLocales();

    @Query("""
            select t.locale as locale, t.slug as slug from WhatIsArticleTranslation t
            where t.articleId = :articleId and t.publishedAt is not null and t.deletedAt is null
            order by t.locale
            """)
    List<AlternateProjection> findPublicAlternates(@Param("articleId") Long articleId);

    interface AlternateProjection {
        String getLocale();
        String getSlug();
    }
}
