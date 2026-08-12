package com.rest.server.domain.studygroup.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.user.entity.User;

class StudyGroupMemberTest {

    @Test
    void associatesUserAndStudyGroupWhenCreated() {
        User user = User.create("member");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");

        StudyGroupMember member = createMember(user, studyGroup);

        assertThat(member.getUser()).isSameAs(user);
        assertThat(member.getStudyGroup()).isSameAs(studyGroup);
        assertThat(user.getStudyGroupMembers()).containsExactly(member);
        assertThat(studyGroup.getStudyGroupMembers()).containsExactly(member);
    }

    @Test
    void cannotAssociateMoreThanOnce() {
        User user = User.create("member");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");
        StudyGroupMember member = createMember(user, studyGroup);

        assertThatThrownBy(() -> member.associate(User.create("other"), StudyGroup.create("other", "소개")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Study group member associations are already assigned");
    }

    private StudyGroupMember createMember(User user, StudyGroup studyGroup) {
        return StudyGroupMember.create(
                user,
                studyGroup,
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.ACTIVE,
                "members/member",
                null,
                null);
    }
}
