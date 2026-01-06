package com.yush.mycloset.outfit.dto.response;

import com.yush.mycloset.outfit.domain.Outfit;

public record OutfitCreateResponse(
        Long id
) {
    public static OutfitCreateResponse from(Outfit outfit) {
        return new OutfitCreateResponse(outfit.getId());
    }
}
