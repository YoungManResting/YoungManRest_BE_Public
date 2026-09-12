package com.rest.server.domain.whatis.entity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.global.entity.BaseEntity;

@Entity
@Table(name = "what_is_article_translation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WhatIsArticleTranslation extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long articleId;
    @Column(nullable = false, length = 10)
    private String locale;
    private Long sourceTranslationId;
    @Column(length = 10)
    private String sourceLocale;
    private Integer sourceContentVersion;
    @Column(nullable = false)
    private int requestedSourceVersion;
    @Column(nullable = false)
    private int contentVersion;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private WhatIsTranslationStatus generationStatus;
    @Column(nullable = false)
    private UUID attemptId;
    @Column(length = 100)
    private String openaiResponseId;
    @Column(length = 80)
    private String generationModel;
    private Instant generationStartedAt;
    @Column(columnDefinition = "text")
    private String errorMessage;
    @Column(length = 200)
    private String title;
    @Column(length = 240)
    private String slug;
    @Column(columnDefinition = "text")
    private String articleMarkdown;
    @Column(length = 200)
    private String metaTitle;
    @Column(length = 320)
    private String metaDescription;
    @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition = "jsonb", nullable = false)
    private List<String> primaryKeywords = List.of();
    @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition = "jsonb", nullable = false)
    private List<WhatIsContent.Faq> faqs = List.of();
    @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition = "jsonb", nullable = false)
    private List<WhatIsContent.Source> sources = List.of();
    private Instant publishedAt;
    private Instant contentUpdatedAt;

    public static WhatIsArticleTranslation create(Long articleId, WhatIsTranslationLocale locale,
            Long sourceTranslationId, int sourceVersion) {
        Objects.requireNonNull(articleId);
        if ((locale == WhatIsTranslationLocale.EN) != (sourceTranslationId == null)) {
            throw new IllegalArgumentException("영어를 기준으로 번역해야 합니다.");
        }
        var translation = new WhatIsArticleTranslation();
        translation.articleId = articleId;
        translation.locale = locale.getCode();
        translation.sourceTranslationId = sourceTranslationId;
        translation.sourceLocale = sourceTranslationId == null ? null : "en";
        translation.schedule(sourceVersion);
        return translation;
    }

    public void schedule(int sourceVersion) {
        if (sourceVersion < 1) throw new IllegalArgumentException("발행된 원문 버전이 필요합니다.");
        requestedSourceVersion = sourceVersion;
        generationStatus = WhatIsTranslationStatus.PENDING;
        attemptId = UUID.randomUUID();
        openaiResponseId = null;
        generationStartedAt = null;
        errorMessage = null;
    }

    public void start() {
        if (generationStatus != WhatIsTranslationStatus.PENDING) throw new IllegalStateException("대기 중인 번역이 아닙니다.");
        generationStatus = WhatIsTranslationStatus.GENERATING;
        generationStartedAt = Instant.now();
    }

    public boolean matches(UUID attempt) {
        return !isDeleted() && generationStatus == WhatIsTranslationStatus.GENERATING && attemptId.equals(attempt);
    }

    public void attachResponse(String responseId, String model) {
        if (responseId == null || responseId.isBlank()) throw new IllegalArgumentException("번역 응답 ID가 없습니다.");
        openaiResponseId = responseId;
        generationModel = model;
    }

    public void fail(String message) {
        generationStatus = WhatIsTranslationStatus.FAILED;
        errorMessage = message;
    }

    public void publish(WhatIsContent content, String candidateSlug) {
        title = content.title();
        if (slug == null) slug = candidateSlug;
        articleMarkdown = content.articleMarkdown();
        metaTitle = content.metaTitle();
        metaDescription = content.metaDescription();
        primaryKeywords = List.copyOf(content.primaryKeywords());
        faqs = List.copyOf(content.faqs());
        sources = List.copyOf(content.references());
        sourceContentVersion = requestedSourceVersion;
        contentVersion++;
        contentUpdatedAt = Instant.now();
        if (publishedAt == null) publishedAt = contentUpdatedAt;
        generationStatus = WhatIsTranslationStatus.IDLE;
        errorMessage = null;
    }
}
