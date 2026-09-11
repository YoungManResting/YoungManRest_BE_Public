package com.rest.server.domain.studygroup.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.rest.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "study_group")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroup extends BaseEntity {

    public static final long MAX_MEMBER_COUNT = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "private", nullable = false)
    private short privateValue;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "studyGroup")
    private final List<StudyGroupMember> studyGroupMembers = new ArrayList<>();

    @Builder
    private StudyGroup(String name, String description) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
    }

    public static StudyGroup create(String name, String description) {
        return StudyGroup.builder()
                .name(name)
                .description(description)
                .build();
    }

    public void updateName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public boolean isPrivate() {
        return privateValue == 1;
    }

    public void updatePrivate(boolean isPrivate) {
        privateValue = (short) (isPrivate ? 1 : 0);
    }

    public List<StudyGroupMember> getStudyGroupMembers() {
        return Collections.unmodifiableList(studyGroupMembers);
    }

    public void addStudyGroupMember(StudyGroupMember studyGroupMember) {
        studyGroupMembers.add(studyGroupMember);
    }
}
