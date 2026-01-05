package com.yush.mycloset.item.dto.response;

import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import java.time.LocalDate;

public record ItemResponse(
        Long id,
        String name,
        Category category,
        String imageUrl,
        Long price,
        String brand,
        LocalDate purchaseDate
) {

    public static ItemResponse of(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getImageUrl(),
                item.getPrice(),
                item.getBrand(),
                item.getPurchaseDate()
        );
    }
}
