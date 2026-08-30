package com.rest.server.domain.studygroup.workspace.entity;

import java.util.Objects;

import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group_source_code_memo")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupSourceCodeMemo extends BaseEntity {

    @Id
    @Column(name = "source_code_id")
    private Long sourceCodeId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_code_id", nullable = false)
    private StudyGroupSourceCode sourceCode;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "time_complexity", nullable = false, columnDefinition = "text")
    private String timeComplexity;

    @Column(name = "space_complexity", nullable = false, columnDefinition = "text")
    private String spaceComplexity;

    @Column(name = "approach", nullable = false, columnDefinition = "text")
    private String approach;

    @Column(name = "key_idea", nullable = false, columnDefinition = "text")
    private String keyIdea;

    private StudyGroupSourceCodeMemo(StudyGroupSourceCode sourceCode) {
        this.sourceCode = Objects.requireNonNull(sourceCode);
        this.timeComplexity = "";
        this.spaceComplexity = "";
        this.approach = "";
        this.keyIdea = "";
    }

    public static StudyGroupSourceCodeMemo create(StudyGroupSourceCode sourceCode) {
        return new StudyGroupSourceCodeMemo(sourceCode);
    }

    public void updateMemo(
            String timeComplexity,
            String spaceComplexity,
            String approach,
            String keyIdea) {
        this.timeComplexity = Objects.requireNonNull(timeComplexity);
        this.spaceComplexity = Objects.requireNonNull(spaceComplexity);
        this.approach = Objects.requireNonNull(approach);
        this.keyIdea = Objects.requireNonNull(keyIdea);
    }

    public void updateCompleted(boolean completed) {
        this.completed = completed;
    }
}
