package com.rest.server.domain.livesession.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.entity.LiveSession;
import com.rest.server.domain.livesession.entity.LiveSession.ChimeMeetingPlacement;

import software.amazon.awssdk.services.chimesdkmeetings.ChimeSdkMeetingsClient;
import software.amazon.awssdk.services.chimesdkmeetings.model.Attendee;
import software.amazon.awssdk.services.chimesdkmeetings.model.CreateAttendeeRequest;
import software.amazon.awssdk.services.chimesdkmeetings.model.CreateAttendeeResponse;
import software.amazon.awssdk.services.chimesdkmeetings.model.MediaCapabilities;

@ExtendWith(MockitoExtension.class)
class ChimeMeetingServiceTest {

    @Mock
    private ChimeSdkMeetingsClient chimeClient;

    @Test
    void createsViewerWithoutFetchingMeetingWhenPlacementIsStored() {
        LiveSession liveSession = LiveSession.start(
                "test-session",
                "테스트 세션",
                "발표자",
                "password-hash",
                "meeting-id",
                new ChimeMeetingPlacement(
                        "ap-northeast-2",
                        "audio-fallback-url",
                        "audio-host-url",
                        "event-ingestion-url",
                        "screen-data-url",
                        "screen-sharing-url",
                        "screen-viewing-url",
                        "signaling-url",
                        "turn-control-url"));
        when(chimeClient.createAttendee(any(CreateAttendeeRequest.class))).thenReturn(CreateAttendeeResponse.builder()
                .attendee(Attendee.builder()
                        .attendeeId("attendee-id")
                        .externalUserId("viewer-id")
                        .joinToken("join-token")
                        .build())
                .build());

        ChimeJoinResponse response = new ChimeMeetingService(chimeClient, "ap-northeast-2")
                .createViewer(liveSession);

        assertThat(response.meeting().meetingId()).isEqualTo("meeting-id");
        assertThat(response.meeting().mediaPlacement().signalingUrl()).isEqualTo("signaling-url");
        ArgumentCaptor<CreateAttendeeRequest> request = ArgumentCaptor.forClass(CreateAttendeeRequest.class);
        verify(chimeClient).createAttendee(request.capture());
        assertThat(request.getValue().capabilities().audio()).isEqualTo(MediaCapabilities.NONE);
        assertThat(request.getValue().capabilities().video()).isEqualTo(MediaCapabilities.RECEIVE);
        assertThat(request.getValue().capabilities().content()).isEqualTo(MediaCapabilities.RECEIVE);
    }
}
