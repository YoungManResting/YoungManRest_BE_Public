package com.rest.server.domain.whatis.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.rest.server.domain.whatis.dto.response.*;
import com.rest.server.domain.whatis.service.WhatIsTranslationQueryService;

@RestController
@RequiredArgsConstructor
public class WhatIsTranslationController {
    private final WhatIsTranslationQueryService queries;

    @GetMapping("/api/what-is/locales")
    public List<String> locales() { return queries.locales(); }

    @GetMapping("/api/what-is/locales/{locale}/articles")
    public List<WhatIsTranslationSummary> list(@PathVariable String locale) { return queries.list(locale); }

    @GetMapping("/api/what-is/locales/{locale}/articles/{slug}")
    public WhatIsLocalizedArticleResponse detail(@PathVariable String locale, @PathVariable String slug) {
        return queries.detail(locale, slug);
    }

    @GetMapping("/api/what-is/articles/{slug}/alternates")
    public List<WhatIsLanguageAlternate> alternates(@PathVariable String slug) { return queries.koreanAlternates(slug); }

}
