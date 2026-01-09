package com.yush.mycloset.item.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ItemCreateRequest(
        @NotNull(message = "이름을 입력해주세요.")
        String name,
        @NotNull(message = "카테고리를 입력해주세요.")
        String category,

        String imageUrl,
        Long price,
        String brand,
        LocalDate purchaseDate
) {
}
