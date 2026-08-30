package com.rest.server.domain.studygroup.workspace.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.global.exception.RestApiException;

@Service
public class StudyGroupCollaborationInternalAccessService {

    @Value("${app.collaboration.internal-secret}")
    private String internalSecret;

    public void assertAuthorized(String providedSecret) {
        if (providedSecret == null || !MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }
}
