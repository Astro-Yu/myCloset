package com.yush.mycloset.item.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ItemCreateRequest(
        @NotBlank(message = "이름을 입력해주세요.")
        @Size(max = 50, message = "아이템 이름은 50자 이하로 입력해주세요.")
        String name,

        @NotBlank(message = "카테고리를 입력해주세요.")
        @Size(max = 50, message = "카테고리는 50자 이하로 입력해주세요.")
        String category,

        @Size(max = 255, message = "이미지 URL은 255자 이하로 입력해주세요.")
        String imageUrl,

        @PositiveOrZero(message = "가격은 0원 이상이어야 합니다.")
        @Max(value = Integer.MAX_VALUE, message = "가격이 허용 범위를 초과했습니다.")
        Long price,

        @Size(max = 50, message = "브랜드는 50자 이하로 입력해주세요.")
        String brand,

        LocalDate purchaseDate
) {
}
