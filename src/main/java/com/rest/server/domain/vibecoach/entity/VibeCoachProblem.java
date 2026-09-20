package com.rest.server.domain.vibecoach.entity;

import com.fasterxml.jackson.databind.JsonNode;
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

@Entity
@Table(name = "vibe_coach_problem")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VibeCoachProblem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problem_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audience_id", nullable = false)
    private VibeCoachAudience audience;

    @Column(nullable = false, length = 200)
    private String slug;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "learning_objective", nullable = false, columnDefinition = "text")
    private String learningObjective;

    @Column(nullable = false, columnDefinition = "text")
    private String scenario;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private JsonNode constraints;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "expected_output", nullable = false, columnDefinition = "jsonb")
    private JsonNode expectedOutput;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private JsonNode rubric;

    @Column(name = "exemplar_prompt", nullable = false, columnDefinition = "text")
    private String exemplarPrompt;

    @Column(name = "exemplar_response", nullable = false, columnDefinition = "text")
    private String exemplarResponse;

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Column(name = "thumbnail_alt", length = 300)
    private String thumbnailAlt;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;
}
