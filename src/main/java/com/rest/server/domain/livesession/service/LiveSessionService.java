package com.rest.server.domain.livesession.service;

import java.text.Normalizer;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.livesession.dto.request.LiveSessionStartRequest;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.dto.response.LiveSessionResponse;
import com.rest.server.domain.livesession.dto.response.LiveSessionStartResponse;
import com.rest.server.domain.livesession.entity.LiveSession;
import com.rest.server.domain.livesession.entity.LiveSession.ChimeMeetingPlacement;
import com.rest.server.domain.livesession.exception.LiveSessionErrorCode;
import com.rest.server.domain.livesession.repository.LiveSessionRepository;
import com.rest.server.domain.livesession.service.ChimeMeetingService.CreatedMeeting;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LiveSessionService {

    public static final String PARTICIPANT_SESSION_ATTRIBUTE = "liveSessionAccessKey";

    public record VerifiedLiveSession(
            LiveSessionResponse response,
            String accessKey) {
    }

    private final LiveSessionRepository liveSessionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ChimeMeetingService chimeMeetingService;

    @Transactional
    public LiveSessionStartResponse start(Long userId, LiveSessionStartRequest request) {
        requireAdmin(userId);

        String sessionName = request.sessionName().trim();
        String presenterName = request.presenterName().trim();
        String slug = toSlug(sessionName);
        String passwordHash = passwordEncoder.encode(request.password());
        CreatedMeeting createdMeeting = chimeMeetingService.createPresenterMeeting();
        ChimeMeetingPlacement chimeMeetingPlacement = toChimeMeetingPlacement(
                createdMeeting.join().meeting());

        LiveSession current = liveSessionRepository
                .findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc()
                .orElse(null);

        if (current != null && current.getSlug().equals(slug)) {
            chimeMeetingService.deleteMeeting(current.getChimeMeetingId());
            current.restart(
                    sessionName,
                    presenterName,
                    passwordHash,
                    createdMeeting.meetingId(),
                    chimeMeetingPlacement);
            return LiveSessionStartResponse.from(
                    LiveSessionResponse.from(current),
                    createdMeeting.join());
        }

        if (current != null) {
            chimeMeetingService.deleteMeeting(current.getChimeMeetingId());
            current.stop();
            liveSessionRepository.flush();
        }

        LiveSession liveSession = liveSessionRepository.findBySlugAndDeletedAtIsNull(slug)
                .map(existing -> {
                    existing.restart(
                            sessionName,
                            presenterName,
                            passwordHash,
                            createdMeeting.meetingId(),
                            chimeMeetingPlacement);
                    return existing;
                })
                .orElseGet(() -> liveSessionRepository.save(
                        LiveSession.start(
                                slug,
                                sessionName,
                                presenterName,
                                passwordHash,
                                createdMeeting.meetingId(),
                                chimeMeetingPlacement)));

        return LiveSessionStartResponse.from(
                LiveSessionResponse.from(liveSession),
                createdMeeting.join());
    }

    @Transactional
    public void stop(Long userId) {
        requireAdmin(userId);
        liveSessionRepository.findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc()
                .ifPresent(liveSession -> {
                    chimeMeetingService.deleteMeeting(liveSession.getChimeMeetingId());
                    liveSession.stop();
                });
    }

    @Transactional
    public LiveSessionStartResponse resume(Long userId, String sessionSlug) {
        requireAdmin(userId);
        LiveSession liveSession = liveSessionRepository
                .findBySlugAndActiveTrueAndDeletedAtIsNull(sessionSlug)
                .orElseThrow(() -> new RestApiException(LiveSessionErrorCode.NOT_FOUND));
        CreatedMeeting resumedMeeting = chimeMeetingService.resumePresenterMeeting(liveSession);

        if (!liveSession.getChimeMeetingId().equals(resumedMeeting.meetingId())) {
            liveSession.replaceChimeMeeting(
                    resumedMeeting.meetingId(),
                    toChimeMeetingPlacement(resumedMeeting.join().meeting()));
        }

        return LiveSessionStartResponse.from(
                LiveSessionResponse.from(liveSession),
                resumedMeeting.join());
    }

    @Transactional(readOnly = true)
    public LiveSessionResponse getCurrent() {
        return LiveSessionResponse.from(findCurrent());
    }

    @Transactional(readOnly = true)
    public VerifiedLiveSession verifyPassword(String password) {
        LiveSession liveSession = findCurrent();
        if (!passwordEncoder.matches(password, liveSession.getPasswordHash())) {
            throw new RestApiException(LiveSessionErrorCode.INVALID_PASSWORD);
        }
        return new VerifiedLiveSession(
                LiveSessionResponse.from(liveSession),
                liveSession.getAccessKey());
    }

    @Transactional(readOnly = true)
    public LiveSessionResponse requireParticipantAccess(
            String sessionSlug,
            String authorizedAccessKey) {
        return LiveSessionResponse.from(
                requireParticipantSession(sessionSlug, authorizedAccessKey));
    }

    @Transactional(readOnly = true)
    public ChimeJoinResponse join(
            String sessionSlug,
            String authorizedAccessKey,
            ChimeJoinResponse previousJoin) {
        LiveSession liveSession = requireParticipantSession(sessionSlug, authorizedAccessKey);
        if (previousJoin != null
                && liveSession.getChimeMeetingId().equals(previousJoin.meeting().meetingId())) {
            return previousJoin;
        }
        return chimeMeetingService.createViewer(liveSession);
    }

    @Transactional(readOnly = true)
    public void requireAdminSession(Long userId, String sessionSlug) {
        requireAdmin(userId);
        liveSessionRepository.findBySlugAndActiveTrueAndDeletedAtIsNull(sessionSlug)
                .orElseThrow(() -> new RestApiException(LiveSessionErrorCode.NOT_FOUND));
    }

    private LiveSession findCurrent() {
        return liveSessionRepository.findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc()
                .orElseThrow(() -> new RestApiException(LiveSessionErrorCode.NOT_FOUND));
    }

    private LiveSession requireParticipantSession(
            String sessionSlug,
            String authorizedAccessKey) {
        LiveSession liveSession = liveSessionRepository
                .findBySlugAndActiveTrueAndDeletedAtIsNull(sessionSlug)
                .orElseThrow(() -> new RestApiException(LiveSessionErrorCode.NOT_FOUND));

        if (!liveSession.getAccessKey().equals(authorizedAccessKey)) {
            throw new RestApiException(LiveSessionErrorCode.ACCESS_DENIED);
        }
        return liveSession;
    }

    private void requireAdmin(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(LiveSessionErrorCode.FORBIDDEN));
        if (!user.isAdmin()) {
            throw new RestApiException(LiveSessionErrorCode.FORBIDDEN);
        }
    }

    private ChimeMeetingPlacement toChimeMeetingPlacement(
            ChimeJoinResponse.MeetingResponse meeting) {
        ChimeJoinResponse.MediaPlacementResponse placement = meeting.mediaPlacement();
        return new ChimeMeetingPlacement(
                meeting.mediaRegion(),
                placement.audioFallbackUrl(),
                placement.audioHostUrl(),
                placement.eventIngestionUrl(),
                placement.screenDataUrl(),
                placement.screenSharingUrl(),
                placement.screenViewingUrl(),
                placement.signalingUrl(),
                placement.turnControlUrl());
    }

    private String toSlug(String sessionName) {
        String slug = Normalizer.normalize(sessionName, Normalizer.Form.NFC)
                .replaceAll("[^\\p{L}\\p{N}]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isBlank()) {
            throw new RestApiException(LiveSessionErrorCode.INVALID_SESSION_NAME);
        }
        return slug;
    }
}
