package com.yush.mycloset.outfit.dto.request;

import java.util.List;

public record OutfitCreateRequest(
        String name,
        List<Long> itemIds
) {
}
