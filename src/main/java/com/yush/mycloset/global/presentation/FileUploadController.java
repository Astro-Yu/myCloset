package com.yush.mycloset.global.presentation;

import com.yush.mycloset.global.application.FileUploader;
import com.yush.mycloset.global.dto.request.FileUploadRequest;
import com.yush.mycloset.global.dto.response.FileUploadResponse;
import com.yush.mycloset.global.dto.response.SuccessResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploader fileUploader;

    @PostMapping("/upload")
    public ResponseEntity<SuccessResponse<FileUploadResponse>> getUploadUrl(@RequestBody FileUploadRequest request) {
        FileUploadResponse response = fileUploader.generateUploadUrl(request);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }
}
