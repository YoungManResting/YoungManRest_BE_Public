package com.rest.server.domain.studygroup.workspace.entity;

import java.util.Objects;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "study_group_source_code_analysis",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_source_code_analysis_source_code",
                columnNames = "source_code_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupSourceCodeAnalysis extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "source_code_analysis_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_code_id", nullable = false)
    private StudyGroupSourceCode sourceCode;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "source_content", nullable = false, columnDefinition = "text")
    private String sourceContent;

    @Column(name = "model", nullable = false, length = 100)
    private String model;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "summary", nullable = false, columnDefinition = "text")
    private String summary;

    @Column(name = "time_complexity", nullable = false, length = 100)
    private String timeComplexity;

    @Column(name = "space_complexity", nullable = false, length = 100)
    private String spaceComplexity;

    @Column(name = "mermaid_code", nullable = false, columnDefinition = "text")
    private String mermaidCode;

    private StudyGroupSourceCodeAnalysis(
            StudyGroupSourceCode sourceCode,
            int versionNumber,
            String sourceContent,
            String model,
            String title,
            String summary,
            String timeComplexity,
            String spaceComplexity,
            String mermaidCode) {
        this.sourceCode = Objects.requireNonNull(sourceCode);
        this.versionNumber = versionNumber;
        this.sourceContent = Objects.requireNonNull(sourceContent);
        this.model = Objects.requireNonNull(model);
        this.title = Objects.requireNonNull(title);
        this.summary = Objects.requireNonNull(summary);
        this.timeComplexity = Objects.requireNonNull(timeComplexity);
        this.spaceComplexity = Objects.requireNonNull(spaceComplexity);
        this.mermaidCode = Objects.requireNonNull(mermaidCode);
    }

    public static StudyGroupSourceCodeAnalysis create(
            StudyGroupSourceCode sourceCode,
            int versionNumber,
            String sourceContent,
            String model,
            String title,
            String summary,
            String timeComplexity,
            String spaceComplexity,
            String mermaidCode) {
        if (versionNumber <= 0) {
            throw new IllegalArgumentException("Version number must be positive");
        }
        return new StudyGroupSourceCodeAnalysis(
                sourceCode,
                versionNumber,
                sourceContent,
                model,
                title,
                summary,
                timeComplexity,
                spaceComplexity,
                mermaidCode);
    }

    public void updateLatest(
            String sourceContent,
            String model,
            String title,
            String summary,
            String timeComplexity,
            String spaceComplexity,
            String mermaidCode) {
        this.versionNumber = 1;
        this.sourceContent = Objects.requireNonNull(sourceContent);
        this.model = Objects.requireNonNull(model);
        this.title = Objects.requireNonNull(title);
        this.summary = Objects.requireNonNull(summary);
        this.timeComplexity = Objects.requireNonNull(timeComplexity);
        this.spaceComplexity = Objects.requireNonNull(spaceComplexity);
        this.mermaidCode = Objects.requireNonNull(mermaidCode);
    }
}
