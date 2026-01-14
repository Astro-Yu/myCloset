package com.yush.mycloset.user.dto.response;

import com.yush.mycloset.user.domain.User;

public record UserCreateResponse(Long id) {
    
    public static UserCreateResponse from(User user) {
        return new UserCreateResponse(user.getId());
    }
}
