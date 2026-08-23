package com.rest.server.domain.livesession.entity;

import java.time.Instant;
import java.util.UUID;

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
@Table(name = "live_session")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LiveSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "live_session_id")
    private Long id;

    @Column(name = "slug", nullable = false, length = 100)
    private String slug;

    @Column(name = "session_name", nullable = false, length = 100)
    private String sessionName;

    @Column(name = "presenter_name", nullable = false, length = 100)
    private String presenterName;

    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Column(name = "access_key", nullable = false, length = 36)
    private String accessKey;

    @Column(name = "chime_meeting_id", length = 36)
    private String chimeMeetingId;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    private LiveSession(
            String slug,
            String sessionName,
            String presenterName,
            String passwordHash,
            String chimeMeetingId) {
        this.slug = slug;
        this.sessionName = sessionName;
        this.presenterName = presenterName;
        this.passwordHash = passwordHash;
        this.chimeMeetingId = chimeMeetingId;
        this.accessKey = UUID.randomUUID().toString();
        this.active = true;
        this.startedAt = Instant.now();
    }

    public static LiveSession start(
            String slug,
            String sessionName,
            String presenterName,
            String passwordHash,
            String chimeMeetingId) {
        return new LiveSession(slug, sessionName, presenterName, passwordHash, chimeMeetingId);
    }

    public void restart(
            String sessionName,
            String presenterName,
            String passwordHash,
            String chimeMeetingId) {
        this.sessionName = sessionName;
        this.presenterName = presenterName;
        this.passwordHash = passwordHash;
        this.chimeMeetingId = chimeMeetingId;
        this.accessKey = UUID.randomUUID().toString();
        this.active = true;
        this.startedAt = Instant.now();
        this.endedAt = null;
    }

    public void stop() {
        this.active = false;
        this.endedAt = Instant.now();
    }
}
