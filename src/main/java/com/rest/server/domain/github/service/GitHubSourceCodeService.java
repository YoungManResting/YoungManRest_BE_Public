package com.rest.server.domain.github.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.dto.response.GitHubSourcePushResponse;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubCommit;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubRepository;
import java.util.List;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeMemoRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupWorkspaceAccessService;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GitHubSourceCodeService {

    private final GitHubConnectionRepository gitHubConnectionRepository;
    private final GitHubApiClient gitHubApiClient;
    private final StudyGroupWorkspaceAccessService workspaceAccessService;
    private final StudyGroupSourceCodeMemoRepository sourceCodeMemoRepository;

    @Transactional(readOnly = true)
    public GitHubSourcePushResponse push(
            Long userId,
            Long studyGroupId,
            Long sourceCodeId,
            Long repositoryId,
            String content,
            String commitMessage) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        if (!sourceCode.getOwner().getId().equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }

        GitHubConnection connection = gitHubConnectionRepository
                .findByUserIdAndDeletedAtIsNull(userId)
                .filter(GitHubConnection::isGithubAppConnected)
                .filter(candidate -> candidate.getGithubInstallationId() != null)
                .orElseThrow(() -> new RestApiException(GithubErrorCode.GITHUB_REPOSITORY_NOT_CONNECTED));
        String installationToken = gitHubApiClient.createInstallationAccessToken(
                connection.getGithubInstallationId());
        GitHubRepository repository = gitHubApiClient.listRepositories(installationToken).stream()
                .filter(candidate -> candidate.id().equals(repositoryId))
                .findFirst()
                .orElseThrow(() -> new RestApiException(GithubErrorCode.GITHUB_REPOSITORY_NOT_FOUND));
        String repositoryToken = gitHubApiClient.createRepositoryAccessToken(
                connection.getGithubInstallationId(),
                repository.id());
        String directory = pathSegment(sourceCode.getStudyGroup().getName()) + "-" + studyGroupId
                + "/" + pathSegment(sourceCode.getProblemTitle()) + "-" + sourceCodeId;
        String solutionPath = directory + "/Solution." + extension(sourceCode.getLanguage());
        GitHubCommit solutionCommit = gitHubApiClient.putFile(
                repositoryToken,
                repository,
                solutionPath,
                content,
                commitMessage(commitMessage, sourceCode.getProblemTitle() + " 풀이 저장", "풀이"));
        StudyGroupSourceCodeMemo memo = sourceCodeMemoRepository
                .findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .orElse(null);
        String memoPath = directory + "/Solution.md";
        gitHubApiClient.putFile(
                repositoryToken,
                repository,
                memoPath,
                memoMarkdown(sourceCode, memo),
                commitMessage(commitMessage, sourceCode.getProblemTitle() + " 메모 저장", "메모"));
        return new GitHubSourcePushResponse(
                solutionCommit.path(), memoPath, repository.htmlUrl(), solutionCommit.htmlUrl());
    }

    private String extension(String language) {
        return "PYTHON".equalsIgnoreCase(language) ? "py" : "java";
    }

    private String commitMessage(String requestedMessage, String defaultMessage, String fileType) {
        if (requestedMessage == null || requestedMessage.isBlank()) {
            return defaultMessage;
        }
        return requestedMessage.trim() + " (" + fileType + ")";
    }

    private String pathSegment(String value) {
        String sanitized = value == null ? "untitled" : value.trim()
                .replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]+", "-")
                .replaceAll("\\s+", " ")
                .replaceAll("^-+|-+$", "");
        return sanitized.isBlank() ? "untitled" : sanitized;
    }

    private String memoMarkdown(StudyGroupSourceCode sourceCode, StudyGroupSourceCodeMemo memo) {
        String timeComplexity = memo == null ? "" : memo.getTimeComplexity();
        String spaceComplexity = memo == null ? "" : memo.getSpaceComplexity();
        String approach = memo == null ? "" : memo.getApproach();
        String keyIdea = memo == null ? "" : memo.getKeyIdea();
        boolean completed = memo != null && memo.isCompleted();
        return "# " + sourceCode.getProblemTitle() + "\n\n"
                + "- 문제 번호: " + sourceCode.getProblemKey() + "\n"
                + "- 완료 여부: " + (completed ? "완료" : "미완료") + "\n\n"
                + "## 시간 복잡도\n\n" + timeComplexity + "\n\n"
                + "## 공간 복잡도\n\n" + spaceComplexity + "\n\n"
                + "## 풀이 방법\n\n" + approach + "\n\n"
                + "## 핵심 아이디어\n\n" + keyIdea + "\n";
    }
}
