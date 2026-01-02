package com.yush.mycloset.global.dto.response;

import com.yush.mycloset.global.exception.ErrorCode;

public record ErrorResponse(
        String code,
        String message,
        int status
) {

    public static ErrorResponse from(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.getCode(), errorCode.getMessage(), errorCode.getStatus().value());
    }
}
