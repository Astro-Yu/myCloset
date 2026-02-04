package com.yush.mycloset.outfit.dto.response;

import com.yush.mycloset.outfit.domain.Outfit;

public record OutfitUpdateResponse(Long id) {
    public static OutfitUpdateResponse from(Outfit outfit) {
        return new OutfitUpdateResponse(outfit.getId());
    }
}
