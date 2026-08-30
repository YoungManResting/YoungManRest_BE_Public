package com.rest.server.domain.community.service;

import java.time.Duration;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.community.dto.response.CommunityImageUploadResponse;
import com.rest.server.domain.community.entity.CommunityAttachment;
import com.rest.server.domain.community.exception.CommunityErrorCode;
import com.rest.server.domain.community.repository.CommunityAttachmentRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
@RequiredArgsConstructor
public class CommunityImageService {

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final Duration UPLOAD_URL_DURATION = Duration.ofMinutes(10);
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final UserRepository userRepository;
    private final CommunityAttachmentRepository communityAttachmentRepository;

    @Value("${app.asset.s3-bucket}")
    private String bucket;

    @Value("${app.asset.cdn-base-url}")
    private String cdnBaseUrl;

    @Transactional
    public CommunityImageUploadResponse createPresignedUpload(Long userId, String contentType, long fileSize) {
        validateImage(contentType, fileSize);
        if (bucket.isBlank() || cdnBaseUrl.isBlank()) {
            throw new RestApiException(CommunityErrorCode.STORAGE_NOT_CONFIGURED);
        }

        User uploader = userRepository.getReferenceById(userId);
        CommunityAttachment attachment = communityAttachmentRepository.save(
                CommunityAttachment.create(uploader, "pending/" + UUID.randomUUID(), contentType, fileSize));
        String objectKey = "community/" + userId + "/" + attachment.getId();
        attachment.changeObjectKey(objectKey);
        String uploadUrl = s3Presigner.presignPutObject(PutObjectPresignRequest.builder()
                .signatureDuration(UPLOAD_URL_DURATION)
                .putObjectRequest(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(objectKey)
                        .contentType(contentType)
                        .build())
                .build())
                .url()
                .toString();
        return new CommunityImageUploadResponse(attachment.getId(), cdnUrl(objectKey), uploadUrl);
    }

    @Transactional(readOnly = true)
    public void assertUploaded(List<CommunityAttachment> attachments) {
        for (CommunityAttachment attachment : attachments) {
            try {
                s3Client.headObject(HeadObjectRequest.builder()
                        .bucket(bucket)
                        .key(attachment.getObjectKey())
                        .build());
            } catch (S3Exception exception) {
                throw new RestApiException(CommunityErrorCode.INVALID_ATTACHMENT);
            }
        }
    }

    public String copyTomshardwareImage(Long userId, String sourceUrl) {
        if (bucket.isBlank() || cdnBaseUrl.isBlank()) {
            throw new RestApiException(CommunityErrorCode.STORAGE_NOT_CONFIGURED);
        }
        URI uri = URI.create(sourceUrl);
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || !uri.getHost().endsWith("futurecdn.net")) {
            throw new RestApiException(CommunityErrorCode.INVALID_IMAGE);
        }
        try {
            HttpResponse<InputStream> response = HTTP_CLIENT.send(HttpRequest.newBuilder(uri)
                    .header("User-Agent", "YoungManRestNewsBot/1.0 (+https://xn--os4bm5dj7a.com)")
                    .GET()
                    .build(), HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RestApiException(CommunityErrorCode.INVALID_IMAGE);
            }
            String contentType = response.headers().firstValue("Content-Type")
                    .map(value -> value.split(";", 2)[0].trim().toLowerCase())
                    .orElse("");
            byte[] bytes;
            try (InputStream input = response.body()) {
                bytes = readImage(input);
            }
            validateImage(contentType, bytes.length);
            String objectKey = "community/" + userId + "/tomshardware/" + UUID.randomUUID();
            s3Client.putObject(PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentType(contentType)
                    .build(), RequestBody.fromBytes(bytes));
            return cdnUrl(objectKey);
        } catch (IOException exception) {
            throw new RestApiException(CommunityErrorCode.INVALID_IMAGE);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RestApiException(CommunityErrorCode.INVALID_IMAGE);
        }
    }

    private byte[] readImage(InputStream input) throws IOException {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (output.size() + read > MAX_IMAGE_SIZE) {
                    throw new RestApiException(CommunityErrorCode.IMAGE_TOO_LARGE);
                }
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private void validateImage(String contentType, long fileSize) {
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new RestApiException(CommunityErrorCode.INVALID_IMAGE);
        }
        if (fileSize > MAX_IMAGE_SIZE) {
            throw new RestApiException(CommunityErrorCode.IMAGE_TOO_LARGE);
        }
    }

    private String cdnUrl(String objectKey) {
        return cdnBaseUrl.replaceAll("/+$", "") + "/" + objectKey;
    }
}
