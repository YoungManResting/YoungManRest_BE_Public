package com.rest.server.domain.whatis.entity;

import java.util.Arrays;
import com.rest.server.domain.whatis.exception.WhatIsErrorCode;
import com.rest.server.global.exception.RestApiException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WhatIsTranslationLocale {
    EN("en", "en", "English"), DE("de", "de", "German"), JA("ja", "ja", "Japanese"),
    FR("fr", "fr", "French"), ES("es", "es", "Spanish"), NL("nl", "nl", "Dutch"),
    PT_BR("pt-br", "pt-BR", "Brazilian Portuguese"), IT("it", "it", "Italian"),
    PL("pl", "pl", "Polish"), ZH_TW("zh-tw", "zh-TW", "Traditional Chinese (Taiwan)");

    private final String code;
    private final String languageTag;
    private final String languageName;

    public static WhatIsTranslationLocale fromCode(String code) {
        return Arrays.stream(values()).filter(locale -> locale.code.equals(code)).findFirst()
                .orElseThrow(() -> new RestApiException(WhatIsErrorCode.NOT_FOUND));
    }

    public static boolean isReservedSlug(String slug) {
        return Arrays.stream(values()).anyMatch(locale -> locale.code.equalsIgnoreCase(slug));
    }
}
