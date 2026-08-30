package com.rest.server.domain.community.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "community_post")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommunityPost extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "community_post_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_board_id", nullable = false)
    private CommunityBoard board;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", nullable = false, columnDefinition = "jsonb")
    private JsonNode content;

    @Column(name = "is_anonymous", nullable = false)
    private boolean anonymous;

    @Column(name = "view_count", nullable = false)
    private long viewCount;

    @Column(name = "seo_slug", length = 200)
    private String seoSlug;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "primary_keywords", columnDefinition = "jsonb")
    private JsonNode primaryKeywords;

    @Column(name = "meta_description", length = 320)
    private String metaDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "faqs", columnDefinition = "jsonb")
    private JsonNode faqs;

    @Column(name = "ai_summary", columnDefinition = "text")
    private String aiSummary;

    @Column(name = "source_url", length = 2048)
    private String sourceUrl;

    private CommunityPost(CommunityBoard board, User author, String title, JsonNode content, boolean anonymous) {
        this.board = board;
        this.author = author;
        this.title = title;
        this.content = content;
        this.anonymous = anonymous;
    }

    public static CommunityPost create(
            CommunityBoard board,
            User author,
            String title,
            JsonNode content,
            boolean anonymous) {
        return new CommunityPost(board, author, title, content, anonymous);
    }

    public void increaseViewCount() {
        viewCount++;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public void applySeo(
            String seoSlug,
            JsonNode primaryKeywords,
            String metaDescription,
            JsonNode faqs,
            String aiSummary) {
        this.seoSlug = seoSlug;
        this.primaryKeywords = primaryKeywords;
        this.metaDescription = metaDescription;
        this.faqs = faqs;
        this.aiSummary = aiSummary;
    }
}
