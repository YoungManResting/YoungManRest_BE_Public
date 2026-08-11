package com.rest.server.domain.file.entity;

import java.util.Objects;

import com.rest.server.domain.folder.entity.Folder;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "source_code")
@DiscriminatorValue("SOURCE_CODE")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SourceCode extends File {

    @Column(name = "language", nullable = false, length = 20)
    private String language;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Builder
    private SourceCode(Folder folder, String name, String language, String content) {
        super(folder, name);
        this.language = Objects.requireNonNull(language);
        this.content = Objects.requireNonNull(content);
    }

    public static SourceCode create(
            Folder folder,
            String name,
            String language,
            String content) {
        return SourceCode.builder()
                .folder(folder)
                .name(name)
                .language(language)
                .content(content)
                .build();
    }
}
