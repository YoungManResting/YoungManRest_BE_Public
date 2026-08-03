package com.rest.server.domain.user.entity;

import java.time.Instant;

import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "nick_name", length = 50)
    private String nickname;

    @Column(name = "github_user_id")
    private Long githubUserId;

    @Column(name = "github_login", length = 100)
    private String githubLogin;

    @Column(name = "github_avatar_url", length = 500)
    private String githubAvatarUrl;

    @Column(name = "github_email", length = 320)
    private String githubEmail;

    @Column(name = "github_installation_id")
    private Long githubInstallationId;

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

    @Column(name = "ads_enabled")
    private Boolean adsEnabled;

    @Column(name = "onboarding_completed_at")
    private Instant onboardingCompletedAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Builder
    private User(
            String nickname,
            Long githubUserId,
            String githubLogin,
            String githubAvatarUrl,
            String githubEmail) {
        this.nickname = nickname;
        this.githubUserId = githubUserId;
        this.githubLogin = githubLogin;
        this.githubAvatarUrl = githubAvatarUrl;
        this.githubEmail = githubEmail;
        this.adsEnabled = Boolean.FALSE;
    }

    public static User create(
            String nickname,
            Long githubUserId,
            String githubLogin,
            String githubAvatarUrl,
            String githubEmail) {
        return User.builder()
                .nickname(nickname)
                .githubUserId(githubUserId)
                .githubLogin(githubLogin)
                .githubAvatarUrl(githubAvatarUrl)
                .githubEmail(githubEmail)
                .build();
    }

    public void updateGitHubProfile(
            String githubLogin,
            String githubAvatarUrl,
            String githubEmail,
            Long githubInstallationId) {
        this.githubLogin = githubLogin;
        this.githubAvatarUrl = githubAvatarUrl;
        this.githubEmail = githubEmail;
        this.githubInstallationId = githubInstallationId;
        this.lastLoginAt = Instant.now();
    }

    public void updateGitHubInstallationId(Long githubInstallationId) {
        this.githubInstallationId = githubInstallationId;
    }

    public void completeOnboarding(
            String nickname,
            Long repositoryId,
            String repositoryName,
            String repositoryUrl,
            String repositoryVisibility,
            String repositoryDefaultBranch) {
        this.nickname = nickname;
        this.repositoryId = repositoryId;
        this.repositoryName = repositoryName;
        this.repositoryUrl = repositoryUrl;
        this.repositoryVisibility = repositoryVisibility;
        this.repositoryDefaultBranch = repositoryDefaultBranch;
        this.onboardingCompletedAt = Instant.now();
    }

    public boolean hasCompletedOnboarding() {
        return onboardingCompletedAt != null && repositoryId != null;
    }
}
