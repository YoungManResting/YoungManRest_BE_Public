package com.rest.server.domain.studygroup.workspace.dto.response;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;

public record StudyGroupDocumentItem(
        Long documentId,
        String key,
        String name,
        String content) {

    public static StudyGroupDocumentItem from(StudyGroupDocument document) {
        String key = "README.md".equals(document.getName()) ? "README" : "SCHEDULE";
        return new StudyGroupDocumentItem(
                document.getId(),
                key,
                document.getName(),
                document.getContent());
    }
}
