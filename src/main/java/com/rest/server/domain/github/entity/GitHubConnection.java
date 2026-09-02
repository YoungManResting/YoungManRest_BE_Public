package com.rest.server.domain.github.entity;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "github_connection")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GitHubConnection extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "github_connection_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "github_user_id", nullable = false)
    private Long githubUserId;

    @Column(name = "github_login", nullable = false, length = 100)
    private String githubLogin;

    @Column(name = "github_avatar_url", length = 500)
    private String githubAvatarUrl;

    @Column(name = "github_email", length = 320)
    private String githubEmail;

    @Column(name = "github_installation_id")
    private Long githubInstallationId;

    @Column(name = "github_app_connected", nullable = false)
    private boolean githubAppConnected;

    @Column(name = "repository_id")
    private Long repositoryId;

    @Column(name = "repository_name", length = 100)
    private String repositoryName;

    @Column(name = "repository_url", length = 500)
    private String repositoryUrl;

    @Column(name = "repository_visibility", length = 20)
    private String repositoryVisibility;

    @Column(name = "repository_default_branch", length = 255)
    private String repositoryDefaultBranch;

    public static GitHubConnection create(
            User user,
            Long githubUserId,
            String githubLogin,
            String githubAvatarUrl,
            Long installationId) {
        GitHubConnection connection = new GitHubConnection();
        connection.user = user;
        connection.connectInstallation(githubUserId, githubLogin, githubAvatarUrl, installationId);
        return connection;
    }

    public void connectInstallation(
            Long githubUserId,
            String githubLogin,
            String githubAvatarUrl,
            Long installationId) {
        this.githubUserId = githubUserId;
        this.githubLogin = githubLogin;
        this.githubAvatarUrl = githubAvatarUrl;
        this.githubInstallationId = installationId;
        this.githubAppConnected = true;
        clearRepository();
    }

    public void connectRepository(
            Long repositoryId,
            String repositoryName,
            String repositoryUrl,
            String repositoryVisibility,
            String repositoryDefaultBranch) {
        this.repositoryId = repositoryId;
        this.repositoryName = repositoryName;
        this.repositoryUrl = repositoryUrl;
        this.repositoryVisibility = repositoryVisibility;
        this.repositoryDefaultBranch = repositoryDefaultBranch;
    }

    public void disconnect() {
        this.githubInstallationId = null;
        this.githubAppConnected = false;
        clearRepository();
    }

    private void clearRepository() {
        this.repositoryId = null;
        this.repositoryName = null;
        this.repositoryUrl = null;
        this.repositoryVisibility = null;
        this.repositoryDefaultBranch = null;
    }
}
