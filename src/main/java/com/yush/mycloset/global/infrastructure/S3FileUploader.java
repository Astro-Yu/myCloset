package com.yush.mycloset.global.infrastructure;

import com.yush.mycloset.global.application.FileUploader;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.dto.request.FileUploadRequest;
import com.yush.mycloset.global.dto.response.FileUploadResponse;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class S3FileUploader implements FileUploader {

    private static final Duration PRESIGNED_URL_EXPIRATION = Duration.ofMinutes(5);

    private final S3Presigner s3Presigner;
    private final ClockHolder clockHolder;

    @Value("${s3.bucket-path}")
    private String bucketPath;
    @Value("${s3.bucket-name}")
    private String bucketName;

    @Override
    public FileUploadResponse generateUploadUrl(FileUploadRequest request) {
        String contentType = request.contentType();
        String filePath = makeFilePath(request);

        PutObjectPresignRequest presignRequest = buildPresignedRequest(filePath, contentType);
        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);

        String presignedUrl = presignedRequest.url().toString();
        String fileUrl = String.format("https://%s.s3.amazonaws.com/%s", bucketName, filePath);

        return new FileUploadResponse(presignedUrl, fileUrl);
    }

    private String makeFilePath(FileUploadRequest request) {
        String extension = extractExtension(request.contentType());
        String datePath = clockHolder.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        return String.format("%s/%s/%s.%s", bucketPath, datePath, UUID.randomUUID(), extension);
    }

    private String extractExtension(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            default -> throw new IllegalArgumentException("지원하지 않는 파일 형식입니다: " + contentType);
        };
    }

    private PutObjectPresignRequest buildPresignedRequest(String filePath, String contentType) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(filePath)
                .contentType(contentType)
                .build();

        return PutObjectPresignRequest.builder()
                .signatureDuration(PRESIGNED_URL_EXPIRATION)
                .putObjectRequest(putObjectRequest)
                .build();
    }
}
