package com.rest.server.domain.form.entity;

import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "form")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Form extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "form_id")
    private Long id;

    @Column(name = "slug", nullable = false, length = 100)
    private String slug;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "subtitle", nullable = false, columnDefinition = "TEXT")
    private String subtitle;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "fields", nullable = false, columnDefinition = "jsonb")
    private List<FormField> fields;

    @Column(name = "published", nullable = false)
    private boolean published;

    private Form(String slug, String title, String subtitle, List<FormField> fields) {
        this.slug = slug;
        this.title = title;
        this.subtitle = subtitle;
        this.fields = fields;
        this.published = false;
    }

    public static Form create(String slug, String title, String subtitle, List<FormField> fields) {
        return new Form(slug, title, subtitle, fields);
    }

    public void update(String slug, String title, String subtitle, List<FormField> fields, boolean published) {
        this.slug = slug;
        this.title = title;
        this.subtitle = subtitle;
        this.fields = fields;
        this.published = published;
    }
}
