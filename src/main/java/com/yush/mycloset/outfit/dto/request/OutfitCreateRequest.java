package com.yush.mycloset.outfit.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OutfitCreateRequest(
        @NotNull(message = "이름을 입력해주세요.")
        String name,
        
        List<Long> itemIds,

        String imageUrl

) {
}
