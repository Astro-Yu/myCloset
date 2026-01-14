package com.yush.mycloset.user.dto.request;

public record UserCreateRequest(
        String nickname,
        String email,
        String password
) {
}
