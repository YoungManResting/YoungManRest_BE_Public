package com.rest.server.domain.github.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubCommit;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubRepository;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeMemoRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupWorkspaceAccessService;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class GitHubSourceCodeServiceTest {

    @Mock
    private GitHubConnectionRepository gitHubConnectionRepository;

    @Mock
    private GitHubApiClient gitHubApiClient;

    @Mock
    private StudyGroupWorkspaceAccessService workspaceAccessService;

    @Mock
    private StudyGroupSourceCodeMemoRepository sourceCodeMemoRepository;

    private GitHubSourceCodeService service;

    @BeforeEach
    void setUp() {
        service = new GitHubSourceCodeService(
                gitHubConnectionRepository,
                gitHubApiClient,
                workspaceAccessService,
                sourceCodeMemoRepository);
    }

    @Test
    void pushesTheOwnedSourceCodeWithAnInstallationToken() {
        StudyGroupSourceCode sourceCode = mock(StudyGroupSourceCode.class);
        StudyGroup studyGroup = mock(StudyGroup.class);
        StudyGroupSourceCodeMemo memo = mock(StudyGroupSourceCodeMemo.class);
        User owner = mock(User.class);
        GitHubConnection connection = connectedRepository();
        when(owner.getId()).thenReturn(7L);
        when(sourceCode.getOwner()).thenReturn(owner);
        when(sourceCode.getLanguage()).thenReturn("PYTHON");
        when(sourceCode.getProblemTitle()).thenReturn("Two Sum");
        when(sourceCode.getProblemKey()).thenReturn("1");
        when(sourceCode.getStudyGroup()).thenReturn(studyGroup);
        when(studyGroup.getName()).thenReturn("Algorithm Study");
        when(sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(20L)).thenReturn(Optional.of(memo));
        when(workspaceAccessService.getSourceCode(10L, 20L)).thenReturn(sourceCode);
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(7L))
                .thenReturn(Optional.of(connection));
        GitHubRepository repository = new GitHubRepository(
                303L, "octocat", "solutions", "https://github.com/octocat/solutions", "main", "private");
        when(gitHubApiClient.createInstallationAccessToken(101L)).thenReturn("installation-list-token");
        when(gitHubApiClient.listRepositories("installation-list-token")).thenReturn(java.util.List.of(repository));
        when(gitHubApiClient.createRepositoryAccessToken(101L, 303L)).thenReturn("installation-token");
        when(gitHubApiClient.putFile(
                "installation-token",
                repository,
                "Algorithm Study-10/Two Sum-20/Solution.py",
                "print('ok')",
                "Two Sum 풀이 저장"))
                .thenReturn(new GitHubCommit(
                        "Algorithm Study-10/Two Sum-20/Solution.py",
                        "https://github.com/octocat/solutions/commit/abc"));

        var response = service.push(7L, 10L, 20L, 303L, "print('ok')", null);

        assertThat(response.path()).isEqualTo("Algorithm Study-10/Two Sum-20/Solution.py");
        assertThat(response.memoPath()).isEqualTo("Algorithm Study-10/Two Sum-20/Solution.md");
        assertThat(response.commitUrl()).endsWith("/commit/abc");
        verify(gitHubApiClient).putFile(
                org.mockito.ArgumentMatchers.eq("installation-token"),
                org.mockito.ArgumentMatchers.eq(repository),
                org.mockito.ArgumentMatchers.eq("Algorithm Study-10/Two Sum-20/Solution.md"),
                org.mockito.ArgumentMatchers.contains("# Two Sum"),
                org.mockito.ArgumentMatchers.eq("Two Sum 메모 저장"));
        verify(workspaceAccessService).assertActiveMember(7L, 10L);
    }

    @Test
    void rejectsPushWhenNoRepositoryIsConnected() {
        StudyGroupSourceCode sourceCode = mock(StudyGroupSourceCode.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(7L);
        when(sourceCode.getOwner()).thenReturn(owner);
        when(workspaceAccessService.getSourceCode(10L, 20L)).thenReturn(sourceCode);
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(7L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.push(7L, 10L, 20L, 303L, "class Main {}", null))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(GithubErrorCode.GITHUB_REPOSITORY_NOT_CONNECTED);
    }

    private GitHubConnection connectedRepository() {
        GitHubConnection connection = mock(GitHubConnection.class);
        when(connection.isGithubAppConnected()).thenReturn(true);
        when(connection.getGithubInstallationId()).thenReturn(101L);
        return connection;
    }
}
