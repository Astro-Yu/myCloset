package com.yush.mycloset.outfit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OutfitCreateRequest(
        @NotBlank(message = "코디 이름을 입력해주세요.")
        @Size(max = 50, message = "코디 이름은 50자 이하로 입력해주세요.")
        String name,

        List<Long> itemIds,

        @Size(max = 255, message = "이미지 URL은 255자 이하로 입력해주세요.")
        String imageUrl
) {
}
