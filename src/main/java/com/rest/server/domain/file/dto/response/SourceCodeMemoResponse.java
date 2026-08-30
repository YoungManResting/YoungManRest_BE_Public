package com.rest.server.domain.file.dto.response;

import com.rest.server.domain.file.entity.SourceCodeMemo;

public record SourceCodeMemoResponse(
        boolean completed,
        String timeComplexity,
        String spaceComplexity,
        String approach,
        String keyIdea) {

    public static SourceCodeMemoResponse empty() {
        return new SourceCodeMemoResponse(false, "", "", "", "");
    }

    public static SourceCodeMemoResponse from(SourceCodeMemo memo) {
        return new SourceCodeMemoResponse(
                memo.isCompleted(),
                memo.getTimeComplexity(),
                memo.getSpaceComplexity(),
                memo.getApproach(),
                memo.getKeyIdea());
    }
}
