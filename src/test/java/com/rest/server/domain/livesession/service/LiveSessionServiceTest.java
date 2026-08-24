package com.rest.server.domain.livesession.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rest.server.domain.livesession.dto.request.LiveSessionStartRequest;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse.AttendeeResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse.MediaPlacementResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse.MeetingResponse;
import com.rest.server.domain.livesession.dto.response.LiveSessionStartResponse;
import com.rest.server.domain.livesession.entity.LiveSession;
import com.rest.server.domain.livesession.entity.LiveSession.ChimeMeetingPlacement;
import com.rest.server.domain.livesession.exception.LiveSessionErrorCode;
import com.rest.server.domain.livesession.repository.LiveSessionRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;
import com.rest.server.domain.livesession.service.ChimeMeetingService.CreatedMeeting;

@ExtendWith(MockitoExtension.class)
class LiveSessionServiceTest {

    @Mock
    private LiveSessionRepository liveSessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ChimeMeetingService chimeMeetingService;

    private LiveSessionService liveSessionService() {
        return new LiveSessionService(
                liveSessionRepository,
                userRepository,
                passwordEncoder,
                chimeMeetingService);
    }

    @Test
    void startsLiveSessionWithNameBasedSlugAndHashedPassword() {
        User admin = mock(User.class);
        when(admin.isAdmin()).thenReturn(true);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(admin));
        when(passwordEncoder.encode("123456")).thenReturn("hashed-password");
        when(chimeMeetingService.createPresenterMeeting()).thenReturn(
                new CreatedMeeting("meeting-id", chimeJoinResponse()));
        when(liveSessionRepository.findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc())
                .thenReturn(Optional.empty());
        when(liveSessionRepository.findBySlugAndDeletedAtIsNull("봄-특강-2026"))
                .thenReturn(Optional.empty());
        when(liveSessionRepository.save(any(LiveSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LiveSessionStartResponse response = liveSessionService().start(
                1L,
                new LiveSessionStartRequest("봄 특강! @ 2026", "김발표", "123456"));

        assertThat(response.sessionName()).isEqualTo("봄 특강! @ 2026");
        assertThat(response.presenterName()).isEqualTo("김발표");
        assertThat(response.sessionSlug()).isEqualTo("봄-특강-2026");
    }

    @Test
    void rejectsIncorrectParticipantPassword() {
        LiveSession liveSession = LiveSession.start(
                "테스트-세션",
                "테스트 세션",
                "발표자",
                "hashed-password",
                "meeting-id",
                chimeMeetingPlacement());
        when(liveSessionRepository.findFirstByActiveTrueAndDeletedAtIsNullOrderByIdDesc())
                .thenReturn(Optional.of(liveSession));
        when(passwordEncoder.matches("000000", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> liveSessionService().verifyPassword("000000"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(LiveSessionErrorCode.INVALID_PASSWORD);
    }

    @Test
    void requiresVerifiedAccessKeyForParticipantAccess() {
        LiveSession liveSession = LiveSession.start(
                "테스트-세션",
                "테스트 세션",
                "발표자",
                "hashed-password",
                "meeting-id",
                chimeMeetingPlacement());
        when(liveSessionRepository.findBySlugAndActiveTrueAndDeletedAtIsNull("테스트-세션"))
                .thenReturn(Optional.of(liveSession));

        assertThatThrownBy(() -> liveSessionService().requireParticipantAccess(
                "테스트-세션",
                null))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(LiveSessionErrorCode.ACCESS_DENIED);
    }

    @Test
    void restartingSameSessionInvalidatesPreviousParticipantAccessKey() {
        LiveSession liveSession = LiveSession.start(
                "테스트-세션",
                "테스트 세션",
                "발표자",
                "old-hash",
                "old-meeting-id",
                chimeMeetingPlacement());
        String previousAccessKey = liveSession.getAccessKey();

        liveSession.restart(
                "테스트 세션",
                "발표자",
                "new-hash",
                "new-meeting-id",
                chimeMeetingPlacement());

        assertThat(liveSession.getAccessKey()).isNotEqualTo(previousAccessKey);
    }

    @Test
    void reusesViewerJoinForTheSameMeeting() {
        LiveSession liveSession = LiveSession.start(
                "테스트-세션",
                "테스트 세션",
                "발표자",
                "hashed-password",
                "meeting-id",
                chimeMeetingPlacement());
        ChimeJoinResponse previousJoin = chimeJoinResponse();
        when(liveSessionRepository.findBySlugAndActiveTrueAndDeletedAtIsNull("테스트-세션"))
                .thenReturn(Optional.of(liveSession));

        ChimeJoinResponse response = liveSessionService().join(
                "테스트-세션",
                liveSession.getAccessKey(),
                previousJoin);

        assertThat(response).isSameAs(previousJoin);
        verifyNoInteractions(chimeMeetingService);
    }

    @Test
    void resumesActiveSessionWithReplacementMeetingWithoutInvalidatingAccess() {
        User admin = mock(User.class);
        when(admin.isAdmin()).thenReturn(true);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(admin));
        LiveSession liveSession = LiveSession.start(
                "테스트-세션",
                "테스트 세션",
                "발표자",
                "hashed-password",
                "expired-meeting-id",
                chimeMeetingPlacement());
        String accessKey = liveSession.getAccessKey();
        when(liveSessionRepository.findBySlugAndActiveTrueAndDeletedAtIsNull("테스트-세션"))
                .thenReturn(Optional.of(liveSession));
        when(chimeMeetingService.resumePresenterMeeting(liveSession)).thenReturn(
                new CreatedMeeting(
                        "replacement-meeting-id",
                        chimeJoinResponse("replacement-meeting-id")));

        LiveSessionStartResponse response = liveSessionService().resume(1L, "테스트-세션");

        assertThat(liveSession.getChimeMeetingId()).isEqualTo("replacement-meeting-id");
        assertThat(liveSession.getAccessKey()).isEqualTo(accessKey);
        assertThat(response.chime().meeting().meetingId()).isEqualTo("replacement-meeting-id");
    }

    private ChimeJoinResponse chimeJoinResponse() {
        return chimeJoinResponse("meeting-id");
    }

    private ChimeJoinResponse chimeJoinResponse(String meetingId) {
        return new ChimeJoinResponse(
                new MeetingResponse(
                        meetingId,
                        "ap-northeast-2",
                        new MediaPlacementResponse(
                                "audio-fallback-url",
                                "audio-host-url",
                                "event-ingestion-url",
                                "screen-data-url",
                                "screen-sharing-url",
                                "screen-viewing-url",
                                "signaling-url",
                                "turn-control-url")),
                new AttendeeResponse("attendee-id", "presenter-id", "join-token"));
    }

    private ChimeMeetingPlacement chimeMeetingPlacement() {
        return new ChimeMeetingPlacement(
                "ap-northeast-2",
                "audio-fallback-url",
                "audio-host-url",
                "event-ingestion-url",
                "screen-data-url",
                "screen-sharing-url",
                "screen-viewing-url",
                "signaling-url",
                "turn-control-url");
    }
}
