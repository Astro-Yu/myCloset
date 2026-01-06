package com.yush.mycloset.outfit.dto.response;

import com.yush.mycloset.outfit.domain.Outfit;
import java.util.List;

public record OutfitResponse(
        Long id,
        String name,
        String imageUrl,
        List<OutfitItemResponse> outfitItems
) {

    public static OutfitResponse of(Outfit outfit, List<OutfitItemResponse> outfitItems) {
        return new OutfitResponse(
                outfit.getId(),
                outfit.getName(),
                outfit.getImageUrl(),
                outfitItems
        );
    }
}
