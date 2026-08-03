package com.rest.server.domain.auth.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Value;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class GitHubAuthController {

    @Value("${app.backend-url}")
    private String backendUrl;

    @GetMapping("/api/auth/github")
    public ResponseEntity<Void> startGitHubLogin() {
        return ResponseEntity.status(302)
                .location(URI.create(backendUrl + "/oauth2/authorization/github"))
                .build();
    }
}
