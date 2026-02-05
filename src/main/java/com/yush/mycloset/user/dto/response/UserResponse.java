package com.yush.mycloset.user.dto.response;

import com.yush.mycloset.user.domain.User;

public record UserResponse(Long id, String nickname) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getNickname());
    }
}
