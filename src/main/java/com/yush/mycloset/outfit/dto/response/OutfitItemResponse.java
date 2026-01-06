package com.yush.mycloset.outfit.dto.response;

import com.yush.mycloset.item.domain.Item;

public record OutfitItemResponse(
        Long itemId,
        String name,
        String brand,
        String category,
        String imageUrl
) {

    public static OutfitItemResponse from(Item item) {
        return new OutfitItemResponse(
                item.getId(),
                item.getName(),
                item.getBrand(),
                item.getCategory().name(),
                item.getImageUrl()
        );
    }
}
