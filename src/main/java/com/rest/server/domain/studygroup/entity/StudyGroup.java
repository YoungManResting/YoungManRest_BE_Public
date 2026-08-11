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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "studyGroup")
    private final List<StudyGroupMember> studyGroupMembers = new ArrayList<>();

    @Builder
    private StudyGroup(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public static StudyGroup create(String name) {
        return StudyGroup.builder()
                .name(name)
                .build();
    }

    public void updateName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public List<StudyGroupMember> getStudyGroupMembers() {
        return Collections.unmodifiableList(studyGroupMembers);
    }

    public void addStudyGroupMember(StudyGroupMember studyGroupMember) {
        studyGroupMembers.add(studyGroupMember);
    }
}
