package com.rest.server.domain.community.entity;

import java.util.Objects;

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

@Getter
@Entity
@Table(name = "community_comment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommunityComment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "community_comment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "community_post_id", nullable = false)
    private CommunityPost post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private CommunityComment parent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    private CommunityComment(CommunityPost post, CommunityComment parent, User author, String content) {
        this.post = Objects.requireNonNull(post);
        this.parent = parent;
        this.author = Objects.requireNonNull(author);
        this.content = Objects.requireNonNull(content);
    }

    public static CommunityComment create(
            CommunityPost post,
            CommunityComment parent,
            User author,
            String content) {
        return new CommunityComment(post, parent, author, content);
    }

    public void updateContent(String content) {
        this.content = Objects.requireNonNull(content);
    }
}
