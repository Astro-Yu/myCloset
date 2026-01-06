package com.yush.mycloset.outfit.dto.response;

import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.outfit.domain.Outfit;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record OutfitResponse(
        Long id,
        String name,
        String imageUrl,
        List<OutfitItemResponse> outfitItems
) {

    public static OutfitResponse of(Outfit outfit, Map<Long, Item> itemMap) {
        List<OutfitItemResponse> itemResponses = outfit.getOutfitItems().stream()
                .map(outfitItem -> {
                    Item item = itemMap.get(outfitItem.getItemId());

                    if (item == null) {
                        return null;
                    }

                    return OutfitItemResponse.from(item);
                })
                .filter(Objects::nonNull) // null 제외
                .toList();

        return new OutfitResponse(
                outfit.getId(),
                outfit.getName(),
                outfit.getImageUrl(),
                itemResponses
        );
    }
}
