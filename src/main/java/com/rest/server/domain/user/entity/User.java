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

    @Column(name = "github_default_url", length = 500)
    private String githubDefaultUrl;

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
            String githubDefaultUrl) {
        this.nickname = nickname;
        this.githubUserId = githubUserId;
        this.githubLogin = githubLogin;
        this.githubAvatarUrl = githubAvatarUrl;
        this.githubDefaultUrl = githubDefaultUrl;
        this.adsEnabled = Boolean.FALSE;
    }

    public static User create(
            String nickname,
            Long githubUserId,
            String githubLogin,
            String githubAvatarUrl,
            String githubDefaultUrl) {
        return User.builder()
                .nickname(nickname)
                .githubUserId(githubUserId)
                .githubLogin(githubLogin)
                .githubAvatarUrl(githubAvatarUrl)
                .githubDefaultUrl(githubDefaultUrl)
                .build();
    }
}
