package com.rest.server.domain.file.dto.response;

import com.rest.server.domain.file.entity.SourceCode;

public record StudyGroupSourceCodeItem(
        Long sourceCodeId,
        Long ownerUserId,
        String ownerNickname,
        String problemKey,
        String problemTitle,
        String language,
        String content) {

    public static StudyGroupSourceCodeItem from(SourceCode sourceCode) {
        return new StudyGroupSourceCodeItem(
                sourceCode.getId(),
                sourceCode.getOwner().getId(),
                sourceCode.getOwner().getNickname(),
                sourceCode.getProblemKey(),
                sourceCode.getProblemTitle(),
                sourceCode.getLanguage(),
                sourceCode.getContent());
    }
}
