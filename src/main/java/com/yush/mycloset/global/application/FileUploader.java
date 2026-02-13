package com.yush.mycloset.global.application;

import com.yush.mycloset.global.dto.request.FileUploadRequest;
import com.yush.mycloset.global.dto.response.FileUploadResponse;

public interface FileUploader {
    FileUploadResponse generateUploadUrl(FileUploadRequest request);
}
