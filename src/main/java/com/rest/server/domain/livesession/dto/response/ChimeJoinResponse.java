package com.rest.server.domain.livesession.dto.response;

import software.amazon.awssdk.services.chimesdkmeetings.model.Attendee;
import software.amazon.awssdk.services.chimesdkmeetings.model.MediaPlacement;
import software.amazon.awssdk.services.chimesdkmeetings.model.Meeting;

public record ChimeJoinResponse(
        MeetingResponse meeting,
        AttendeeResponse attendee) {

    public static ChimeJoinResponse from(Meeting meeting, Attendee attendee) {
        return from(MeetingResponse.from(meeting), attendee);
    }

    public static ChimeJoinResponse from(MeetingResponse meeting, Attendee attendee) {
        return new ChimeJoinResponse(
                meeting,
                AttendeeResponse.from(attendee));
    }

    public record MeetingResponse(
            String meetingId,
            String mediaRegion,
            MediaPlacementResponse mediaPlacement) {

        private static MeetingResponse from(Meeting meeting) {
            return new MeetingResponse(
                    meeting.meetingId(),
                    meeting.mediaRegion(),
                    MediaPlacementResponse.from(meeting.mediaPlacement()));
        }
    }

    public record MediaPlacementResponse(
            String audioFallbackUrl,
            String audioHostUrl,
            String eventIngestionUrl,
            String screenDataUrl,
            String screenSharingUrl,
            String screenViewingUrl,
            String signalingUrl,
            String turnControlUrl) {

        private static MediaPlacementResponse from(MediaPlacement placement) {
            return new MediaPlacementResponse(
                    placement.audioFallbackUrl(),
                    placement.audioHostUrl(),
                    placement.eventIngestionUrl(),
                    placement.screenDataUrl(),
                    placement.screenSharingUrl(),
                    placement.screenViewingUrl(),
                    placement.signalingUrl(),
                    placement.turnControlUrl());
        }
    }

    public record AttendeeResponse(
            String attendeeId,
            String externalUserId,
            String joinToken) {

        private static AttendeeResponse from(Attendee attendee) {
            return new AttendeeResponse(
                    attendee.attendeeId(),
                    attendee.externalUserId(),
                    attendee.joinToken());
        }
    }
}
