package com.rest.server.domain.studygroup.entity;

import java.util.Objects;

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
@Table(name = "study_group")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyGroup extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_group_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "github_directory_name", length = 100)
    private String githubDirectoryName;

    @Builder
    private StudyGroup(String name, String githubDirectoryName) {
        this.name = Objects.requireNonNull(name);
        this.githubDirectoryName = githubDirectoryName;
    }

    public static StudyGroup create(String name, String githubDirectoryName) {
        return StudyGroup.builder()
                .name(name)
                .githubDirectoryName(githubDirectoryName)
                .build();
    }
}
