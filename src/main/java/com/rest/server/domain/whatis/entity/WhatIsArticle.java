package com.rest.server.domain.whatis.entity;

import java.time.Instant;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "what_is_article")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WhatIsArticle extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 300)
    private String topic;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private WhatIsStatus status;
    @Column(length = 200)
    private String title;
    @Column(length = 240, unique = true)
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
    @Column(length = 100)
    private String openaiResponseId;
    @Column(length = 100)
    private String researchResponseId;
    @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition = "jsonb", nullable = false)
    private List<WhatIsResearchSource> researchSources = List.of();
    @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false)
    private WhatIsGenerationPhase generationPhase = WhatIsGenerationPhase.RESEARCH;
    @Column(length = 80)
    private String generationModel;
    @Column(columnDefinition = "text")
    private String errorMessage;
    private Long createdByUserId;
    private Instant generationStartedAt;
    private Instant publishedAt;
    @Column(nullable = false)
    private int contentVersion;

    public static WhatIsArticle create(String topic, Long userId) {
        WhatIsArticle article = new WhatIsArticle();
        article.topic = topic.strip();
        article.createdByUserId = userId;
        article.status = WhatIsStatus.PENDING;
        return article;
    }

    public void startGeneration() {
        status = WhatIsStatus.GENERATING;
        generationStartedAt = Instant.now();
        openaiResponseId = null;
        researchResponseId = null;
        researchSources = List.of();
        generationPhase = WhatIsGenerationPhase.RESEARCH;
        errorMessage = null;
    }

    public void attachResearchResponse(String responseId, String model) {
        openaiResponseId = responseId;
        researchResponseId = responseId;
        generationModel = model;
    }

    public void startArticleGeneration(String responseId, List<WhatIsResearchSource> sources, String model) {
        openaiResponseId = responseId;
        researchSources = List.copyOf(sources);
        generationPhase = WhatIsGenerationPhase.ARTICLE;
        generationModel = model;
    }

    public void fail(String message) {
        status = WhatIsStatus.FAILED;
        errorMessage = message;
    }

    public void publish(WhatIsContent content, String slug) {
        title = content.title();
        metaTitle = content.metaTitle();
        metaDescription = content.metaDescription();
        articleMarkdown = content.articleMarkdown();
        primaryKeywords = List.copyOf(content.primaryKeywords());
        faqs = List.copyOf(content.faqs());
        sources = List.copyOf(content.references());
        this.slug = slug;
        publishedAt = Instant.now();
        contentVersion++;
        status = WhatIsStatus.PUBLISHED;
        errorMessage = null;
    }
}
