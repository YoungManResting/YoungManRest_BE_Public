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

    @Column(name = "chime_media_region", length = 32)
    private String chimeMediaRegion;

    @Column(name = "chime_audio_fallback_url", length = 500)
    private String chimeAudioFallbackUrl;

    @Column(name = "chime_audio_host_url", length = 500)
    private String chimeAudioHostUrl;

    @Column(name = "chime_event_ingestion_url", length = 500)
    private String chimeEventIngestionUrl;

    @Column(name = "chime_screen_data_url", length = 500)
    private String chimeScreenDataUrl;

    @Column(name = "chime_screen_sharing_url", length = 500)
    private String chimeScreenSharingUrl;

    @Column(name = "chime_screen_viewing_url", length = 500)
    private String chimeScreenViewingUrl;

    @Column(name = "chime_signaling_url", length = 500)
    private String chimeSignalingUrl;

    @Column(name = "chime_turn_control_url", length = 500)
    private String chimeTurnControlUrl;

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
            String chimeMeetingId,
            ChimeMeetingPlacement chimeMeetingPlacement) {
        this.slug = slug;
        this.sessionName = sessionName;
        this.presenterName = presenterName;
        this.passwordHash = passwordHash;
        this.chimeMeetingId = chimeMeetingId;
        updateChimeMeetingPlacement(chimeMeetingPlacement);
        this.accessKey = UUID.randomUUID().toString();
        this.active = true;
        this.startedAt = Instant.now();
    }

    public static LiveSession start(
            String slug,
            String sessionName,
            String presenterName,
            String passwordHash,
            String chimeMeetingId,
            ChimeMeetingPlacement chimeMeetingPlacement) {
        return new LiveSession(
                slug,
                sessionName,
                presenterName,
                passwordHash,
                chimeMeetingId,
                chimeMeetingPlacement);
    }

    public void restart(
            String sessionName,
            String presenterName,
            String passwordHash,
            String chimeMeetingId,
            ChimeMeetingPlacement chimeMeetingPlacement) {
        this.sessionName = sessionName;
        this.presenterName = presenterName;
        this.passwordHash = passwordHash;
        this.chimeMeetingId = chimeMeetingId;
        updateChimeMeetingPlacement(chimeMeetingPlacement);
        this.accessKey = UUID.randomUUID().toString();
        this.active = true;
        this.startedAt = Instant.now();
        this.endedAt = null;
    }

    public void stop() {
        this.active = false;
        this.endedAt = Instant.now();
    }

    public void replaceChimeMeeting(
            String chimeMeetingId,
            ChimeMeetingPlacement chimeMeetingPlacement) {
        this.chimeMeetingId = chimeMeetingId;
        updateChimeMeetingPlacement(chimeMeetingPlacement);
    }

    private void updateChimeMeetingPlacement(ChimeMeetingPlacement placement) {
        this.chimeMediaRegion = placement.mediaRegion();
        this.chimeAudioFallbackUrl = placement.audioFallbackUrl();
        this.chimeAudioHostUrl = placement.audioHostUrl();
        this.chimeEventIngestionUrl = placement.eventIngestionUrl();
        this.chimeScreenDataUrl = placement.screenDataUrl();
        this.chimeScreenSharingUrl = placement.screenSharingUrl();
        this.chimeScreenViewingUrl = placement.screenViewingUrl();
        this.chimeSignalingUrl = placement.signalingUrl();
        this.chimeTurnControlUrl = placement.turnControlUrl();
    }

    public record ChimeMeetingPlacement(
            String mediaRegion,
            String audioFallbackUrl,
            String audioHostUrl,
            String eventIngestionUrl,
            String screenDataUrl,
            String screenSharingUrl,
            String screenViewingUrl,
            String signalingUrl,
            String turnControlUrl) {
    }
}
