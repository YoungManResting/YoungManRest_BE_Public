package com.rest.server.domain.whatis.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.whatis.dto.request.CreateWhatIsTopicRequest;
import com.rest.server.domain.whatis.dto.response.WhatIsArticleResponse;
import com.rest.server.domain.whatis.service.WhatIsArticleService;
import com.rest.server.domain.whatis.exception.WhatIsErrorCode;
import com.rest.server.global.exception.RestApiException;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class WhatIsArticleController {
    private final WhatIsArticleService service;

    @GetMapping("/api/admin/what-is/articles")
    public List<WhatIsArticleResponse> adminList(@AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return service.adminList(userId(principal));
    }

    @PostMapping("/api/admin/what-is/articles")
    public WhatIsArticleResponse create(@AuthenticationPrincipal ApplicationUserPrincipal principal,
            @Valid @RequestBody CreateWhatIsTopicRequest request) {
        return service.create(userId(principal), request.topic());
    }

    @PostMapping("/api/admin/what-is/articles/{id}/generate")
    public WhatIsArticleResponse generate(@AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long id) {
        return service.start(userId(principal), id);
    }

    @DeleteMapping("/api/admin/what-is/articles/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long id) {
        service.delete(userId(principal), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/what-is/articles")
    public List<WhatIsArticleResponse> published() {
        return service.published();
    }

    @GetMapping("/api/what-is/articles/{slug}")
    public WhatIsArticleResponse detail(@PathVariable String slug) {
        return service.detail(slug);
    }

    private Long userId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(WhatIsErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }

}
