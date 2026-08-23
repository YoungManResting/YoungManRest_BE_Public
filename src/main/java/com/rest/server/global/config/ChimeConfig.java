package com.rest.server.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.chimesdkmeetings.ChimeSdkMeetingsClient;

@Configuration
public class ChimeConfig {

    @Bean
    public ChimeSdkMeetingsClient chimeSdkMeetingsClient(
            @Value("${app.live.chime-region}") String region) {
        return ChimeSdkMeetingsClient.builder()
                .region(Region.of(region))
                .build();
    }
}
