package com.rest.server.domain.studygroup.workspace.dto.response;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;

public record SourceCodeMemoResponse(
        boolean completed,
        String timeComplexity,
        String spaceComplexity,
        String approach,
        String keyIdea) {

    public static SourceCodeMemoResponse empty() {
        return new SourceCodeMemoResponse(false, "", "", "", "");
    }

    public static SourceCodeMemoResponse from(StudyGroupSourceCodeMemo memo) {
        return new SourceCodeMemoResponse(
                memo.isCompleted(),
                memo.getTimeComplexity(),
                memo.getSpaceComplexity(),
                memo.getApproach(),
                memo.getKeyIdea());
    }
}
