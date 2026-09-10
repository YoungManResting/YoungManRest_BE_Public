package com.rest.server.domain.studygroup.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.time.Instant;
import java.util.Objects;

import com.rest.server.domain.studygroup.entity.enums.StudyGroupJoinRequestStatus;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "study_group_join_request")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupJoinRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_join_request_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "applicant_user_id", nullable = false)
    private User applicant;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedByUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudyGroupJoinRequestStatus status;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    private StudyGroupJoinRequest(StudyGroup studyGroup, User applicant) {
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.applicant = Objects.requireNonNull(applicant);
        this.status = StudyGroupJoinRequestStatus.PENDING;
        this.requestedAt = Instant.now();
    }

    public static StudyGroupJoinRequest create(StudyGroup studyGroup, User applicant) {
        return new StudyGroupJoinRequest(studyGroup, applicant);
    }

    public void resubmit() {
        status = StudyGroupJoinRequestStatus.PENDING;
        requestedAt = Instant.now();
        reviewedByUser = null;
        reviewedAt = null;
    }

    public void approve(User reviewer) {
        status = StudyGroupJoinRequestStatus.APPROVED;
        reviewedByUser = Objects.requireNonNull(reviewer);
        reviewedAt = Instant.now();
    }

    public void reject(User reviewer) {
        status = StudyGroupJoinRequestStatus.REJECTED;
        reviewedByUser = Objects.requireNonNull(reviewer);
        reviewedAt = Instant.now();
    }

    public void cancel() {
        status = StudyGroupJoinRequestStatus.CANCELED;
        reviewedByUser = null;
        reviewedAt = Instant.now();
    }
}
