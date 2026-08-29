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
}
