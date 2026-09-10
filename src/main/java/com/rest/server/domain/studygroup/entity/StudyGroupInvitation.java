package com.rest.server.domain.studygroup.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.time.Instant;
import java.util.Objects;

import com.rest.server.domain.studygroup.entity.enums.StudyGroupInvitationStatus;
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
@Table(name = "study_group_invitation")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroupInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_invitation_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "invited_user_id", nullable = false)
    private User invitedUser;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "invited_by_user_id", nullable = false)
    private User invitedByUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudyGroupInvitationStatus status;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Column(name = "responded_at")
    private Instant respondedAt;

    private StudyGroupInvitation(StudyGroup studyGroup, User invitedUser, User invitedByUser) {
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.invitedUser = Objects.requireNonNull(invitedUser);
        this.invitedByUser = Objects.requireNonNull(invitedByUser);
        this.status = StudyGroupInvitationStatus.PENDING;
        this.sentAt = Instant.now();
    }

    public static StudyGroupInvitation create(StudyGroup studyGroup, User invitedUser, User invitedByUser) {
        return new StudyGroupInvitation(studyGroup, invitedUser, invitedByUser);
    }

    public void accept() {
        status = StudyGroupInvitationStatus.ACCEPTED;
        respondedAt = Instant.now();
    }

    public void reject() {
        status = StudyGroupInvitationStatus.REJECTED;
        respondedAt = Instant.now();
    }

    public void resend(User inviter) {
        invitedByUser = Objects.requireNonNull(inviter);
        status = StudyGroupInvitationStatus.PENDING;
        sentAt = Instant.now();
        respondedAt = null;
    }
}
