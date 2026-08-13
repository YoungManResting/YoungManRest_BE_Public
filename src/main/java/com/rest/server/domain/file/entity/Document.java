package com.rest.server.domain.file.entity;

import java.util.Objects;

import org.hibernate.annotations.DynamicUpdate;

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
@Table(name = "document")
@DiscriminatorValue("DOCUMENT")
@DynamicUpdate
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Document extends File {

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "yjs_state")
    private byte[] yjsState;

    @Builder
    private Document(Folder folder, String name, String content) {
        super(folder, name);
        this.content = Objects.requireNonNull(content);
    }

    public static Document create(Folder folder, String name, String content) {
        return Document.builder()
                .folder(folder)
                .name(name)
                .content(content)
                .build();
    }

    public void updateContent(String content) {
        this.content = Objects.requireNonNull(content);
    }

    public void updateYjsState(byte[] yjsState) {
        this.yjsState = Objects.requireNonNull(yjsState);
    }
}
