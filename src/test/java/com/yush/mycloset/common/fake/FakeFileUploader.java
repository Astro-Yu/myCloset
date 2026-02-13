package com.yush.mycloset.common.fake;

import com.yush.mycloset.global.application.FileUploader;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.dto.request.FileUploadRequest;
import com.yush.mycloset.global.dto.response.FileUploadResponse;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class FakeFileUploader implements FileUploader {

    @Autowired
    private ClockHolder clockHolder;

    @Value("${s3.bucket-path}")
    private String bucketPath;
    @Value("${s3.bucket-name}")
    private String bucketName;

    @Override
    public FileUploadResponse generateUploadUrl(FileUploadRequest request) {
        String filePath = makeFilePath(request);

        String presignedUrl = "https://fake-s3-presigned.com/" + filePath + "?token=test-token";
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
}
