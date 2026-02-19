package com.yush.mycloset.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    INTERNAL_SERVER_ERROR("G-001", "오류가 발생했습니다. 관리자에게 문의하세요.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_INPUT("G-002", "유효하지 않은 입력입니다.", HttpStatus.BAD_REQUEST),

    INVALID_CATEGORY_ERROR("I-001", "유효하지 않은 카테고리입니다.", HttpStatus.BAD_REQUEST),
    ITEM_NOT_FOUND("I-002", "존재하지 않는 아이템입니다.", HttpStatus.NOT_FOUND),

    USER_NOT_FOUND("U-001", "존재하지 않는 유저입니다.", HttpStatus.NOT_FOUND),
    USER_EMAIL_CONFLICT("U-002", "이미 존재하는 이메일입니다.", HttpStatus.CONFLICT),

    OUTFIT_NOT_FOUND("O-001", "존재하지 않는 코디입니다.", HttpStatus.NOT_FOUND),

    PASSWORD_NOT_MATCH("A-001", "비밀번호가 일치하지 않습니다.", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("A-002", "토큰이 만료되었습니다.", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN("A-003", "유효하지 않은 토큰입니다.", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED("A-004", "인증이 필요합니다.", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("A-005", "해당 리소스에 대한 접근 권한이 없습니다.", HttpStatus.FORBIDDEN),
    USER_UNAUTHENTICATED("A-006", "로그인이 필요한 서비스입니다.", HttpStatus.UNAUTHORIZED),
    ;


    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}
