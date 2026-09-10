package com.rest.server.domain.user.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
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

    @Generated(event = EventType.INSERT)
    @Column(name = "ads_enabled", nullable = false, insertable = false)
    private boolean adsEnabled;

    @Generated(event = EventType.INSERT)
    @Column(name = "is_admin", nullable = false, insertable = false)
    private boolean admin;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "last_active_at")
    private Instant lastActiveAt;

    @Column(name = "last_nickname_changed_at")
    private Instant lastNicknameChangedAt;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "user")
    private final List<StudyGroupMember> studyGroupMembers = new ArrayList<>();

    private User(String nickname) {
        this.nickname = nickname;
    }

    public static User create(String nickname) {
        return new User(nickname);
    }

    public void recordLogin() {
        this.lastLoginAt = Instant.now();
    }

    public void changeNickname(String nickname, Instant changedAt) {
        this.nickname = nickname;
        this.lastNicknameChangedAt = changedAt;
    }

    public List<StudyGroupMember> getStudyGroupMembers() {
        return Collections.unmodifiableList(studyGroupMembers);
    }

    public void addStudyGroupMember(StudyGroupMember studyGroupMember) {
        studyGroupMembers.add(studyGroupMember);
    }
}
