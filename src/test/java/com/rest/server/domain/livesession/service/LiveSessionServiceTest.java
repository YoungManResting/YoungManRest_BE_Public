package com.rest.server.domain.livesession.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rest.server.domain.livesession.dto.request.LiveSessionStartRequest;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.dto.response.LiveSessionStartResponse;
import com.rest.server.domain.livesession.entity.LiveSession;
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
                new CreatedMeeting("meeting-id", mock(ChimeJoinResponse.class)));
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
                "meeting-id");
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
                "meeting-id");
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
                "old-meeting-id");
        String previousAccessKey = liveSession.getAccessKey();

        liveSession.restart("테스트 세션", "발표자", "new-hash", "new-meeting-id");

        assertThat(liveSession.getAccessKey()).isNotEqualTo(previousAccessKey);
    }
}
