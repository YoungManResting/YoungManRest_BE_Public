package com.rest.server.domain.portfolio.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
@Table(name = "portfolio")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Portfolio extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "portfolio_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", nullable = false, columnDefinition = "jsonb")
    private JsonNode content;

    @Column(name = "published", nullable = false)
    private boolean published;

    private Portfolio(User user, String title, JsonNode content) {
        this.user = user;
        this.title = title;
        this.content = content;
    }

    public static Portfolio create(User user, String title, JsonNode content) {
        return new Portfolio(user, title, content);
    }

    public void update(String title, JsonNode content) {
        this.title = title;
        this.content = content;
    }

    public void updatePublished(boolean published) {
        this.published = published;
    }
}
