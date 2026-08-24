package com.rest.server.domain.livesession.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse.MediaPlacementResponse;
import com.rest.server.domain.livesession.dto.response.ChimeJoinResponse.MeetingResponse;
import com.rest.server.domain.livesession.entity.LiveSession;
import com.rest.server.domain.livesession.exception.LiveSessionErrorCode;
import com.rest.server.global.exception.RestApiException;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.chimesdkmeetings.ChimeSdkMeetingsClient;
import software.amazon.awssdk.services.chimesdkmeetings.model.Attendee;
import software.amazon.awssdk.services.chimesdkmeetings.model.AttendeeCapabilities;
import software.amazon.awssdk.services.chimesdkmeetings.model.ContentFeatures;
import software.amazon.awssdk.services.chimesdkmeetings.model.ContentResolution;
import software.amazon.awssdk.services.chimesdkmeetings.model.CreateAttendeeRequest;
import software.amazon.awssdk.services.chimesdkmeetings.model.CreateMeetingRequest;
import software.amazon.awssdk.services.chimesdkmeetings.model.DeleteMeetingRequest;
import software.amazon.awssdk.services.chimesdkmeetings.model.Meeting;
import software.amazon.awssdk.services.chimesdkmeetings.model.MeetingFeaturesConfiguration;
import software.amazon.awssdk.services.chimesdkmeetings.model.MediaCapabilities;
import software.amazon.awssdk.services.chimesdkmeetings.model.NotFoundException;

@Service
public class ChimeMeetingService {

    private final ChimeSdkMeetingsClient chimeClient;
    private final String mediaRegion;

    public ChimeMeetingService(
            ChimeSdkMeetingsClient chimeClient,
            @Value("${app.live.chime-region}") String mediaRegion) {
        this.chimeClient = chimeClient;
        this.mediaRegion = mediaRegion;
    }

    public CreatedMeeting createPresenterMeeting() {
        Meeting meeting = null;
        try {
            meeting = chimeClient.createMeeting(CreateMeetingRequest.builder()
                    .clientRequestToken(UUID.randomUUID().toString())
                    .externalMeetingId("live-" + UUID.randomUUID())
                    .mediaRegion(mediaRegion)
                    .meetingFeatures(MeetingFeaturesConfiguration.builder()
                            .content(ContentFeatures.builder()
                                    .maxResolution(ContentResolution.FHD)
                                    .build())
                            .build())
                    .build()).meeting();

            Attendee attendee = createPresenterAttendee(meeting.meetingId());

            return new CreatedMeeting(
                    meeting.meetingId(),
                    ChimeJoinResponse.from(meeting, attendee));
        } catch (SdkException exception) {
            if (meeting != null) deleteMeetingQuietly(meeting.meetingId());
            throw new RestApiException(LiveSessionErrorCode.BROADCAST_UNAVAILABLE);
        }
    }

    public ChimeJoinResponse createViewer(LiveSession liveSession) {
        try {
            Attendee attendee = createAttendee(
                    liveSession.getChimeMeetingId(),
                    "viewer-" + UUID.randomUUID(),
                    AttendeeCapabilities.builder()
                            .audio(MediaCapabilities.NONE)
                            .video(MediaCapabilities.RECEIVE)
                            .content(MediaCapabilities.RECEIVE)
                            .build());
            return ChimeJoinResponse.from(toMeetingResponse(liveSession), attendee);
        } catch (SdkException exception) {
            throw new RestApiException(LiveSessionErrorCode.BROADCAST_UNAVAILABLE);
        }
    }

    public CreatedMeeting resumePresenterMeeting(LiveSession liveSession) {
        try {
            Attendee attendee = createPresenterAttendee(liveSession.getChimeMeetingId());
            return new CreatedMeeting(
                    liveSession.getChimeMeetingId(),
                    ChimeJoinResponse.from(toMeetingResponse(liveSession), attendee));
        } catch (NotFoundException exception) {
            return createPresenterMeeting();
        } catch (SdkException exception) {
            throw new RestApiException(LiveSessionErrorCode.BROADCAST_UNAVAILABLE);
        }
    }

    public void deleteMeeting(String meetingId) {
        if (meetingId == null) {
            return;
        }

        try {
            chimeClient.deleteMeeting(DeleteMeetingRequest.builder()
                    .meetingId(meetingId)
                    .build());
        } catch (NotFoundException exception) {
            return;
        } catch (SdkException exception) {
            throw new RestApiException(LiveSessionErrorCode.BROADCAST_UNAVAILABLE);
        }
    }

    private void deleteMeetingQuietly(String meetingId) {
        try {
            chimeClient.deleteMeeting(DeleteMeetingRequest.builder()
                    .meetingId(meetingId)
                    .build());
        } catch (SdkException ignored) {
            // The original create failure remains the actionable error.
        }
    }

    private Attendee createAttendee(
            String meetingId,
            String externalUserId,
            AttendeeCapabilities capabilities) {
        return chimeClient.createAttendee(CreateAttendeeRequest.builder()
                .meetingId(meetingId)
                .externalUserId(externalUserId)
                .capabilities(capabilities)
                .build()).attendee();
    }

    private Attendee createPresenterAttendee(String meetingId) {
        return createAttendee(
                meetingId,
                "presenter-" + UUID.randomUUID(),
                AttendeeCapabilities.builder()
                        .audio(MediaCapabilities.NONE)
                        .video(MediaCapabilities.NONE)
                        .content(MediaCapabilities.SEND)
                        .build());
    }

    private MeetingResponse toMeetingResponse(LiveSession liveSession) {
        return new MeetingResponse(
                liveSession.getChimeMeetingId(),
                liveSession.getChimeMediaRegion(),
                new MediaPlacementResponse(
                        liveSession.getChimeAudioFallbackUrl(),
                        liveSession.getChimeAudioHostUrl(),
                        liveSession.getChimeEventIngestionUrl(),
                        liveSession.getChimeScreenDataUrl(),
                        liveSession.getChimeScreenSharingUrl(),
                        liveSession.getChimeScreenViewingUrl(),
                        liveSession.getChimeSignalingUrl(),
                        liveSession.getChimeTurnControlUrl()));
    }

    public record CreatedMeeting(
            String meetingId,
            ChimeJoinResponse join) {
    }
}
