package com.rest.server.domain.file.dto.response;

import com.rest.server.domain.file.entity.Document;

public record StudyGroupDocumentItem(
        Long documentId,
        String key,
        String name,
        String content) {

    public static StudyGroupDocumentItem from(Document document) {
        String key = "README.md".equals(document.getName()) ? "README" : "SCHEDULE";
        return new StudyGroupDocumentItem(
                document.getId(),
                key,
                document.getName(),
                document.getContent());
    }
}
