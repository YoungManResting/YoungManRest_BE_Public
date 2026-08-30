package com.rest.server.domain.file.dto.response;

public record StudyGroupSourceCodeItem(
        Long sourceCodeId,
        Long ownerUserId,
        String ownerNickname,
        String problemKey,
        String problemTitle,
        String language,
        boolean completed) {
}
