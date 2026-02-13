package com.yush.mycloset.global.dto.response;

public record FileUploadResponse(String presignedUrl, String fileUrl) {
}
