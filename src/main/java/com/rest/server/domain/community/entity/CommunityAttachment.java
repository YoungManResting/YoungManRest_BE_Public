package com.rest.server.domain.community.entity;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "community_attachment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommunityAttachment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "community_attachment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_post_id")
    private CommunityPost post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploader_id", nullable = false)
    private User uploader;

    @Column(name = "object_key", nullable = false, length = 500)
    private String objectKey;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    private CommunityAttachment(User uploader, String objectKey, String contentType, long fileSize) {
        this.uploader = uploader;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }

    public static CommunityAttachment create(User uploader, String objectKey, String contentType, long fileSize) {
        return new CommunityAttachment(uploader, objectKey, contentType, fileSize);
    }

    public void changeObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }

    public void attachTo(CommunityPost post) {
        this.post = post;
    }
}
