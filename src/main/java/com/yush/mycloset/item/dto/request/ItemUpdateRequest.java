package com.yush.mycloset.item.dto.request;

import java.time.LocalDate;

public record ItemUpdateRequest(
        String name,
        String category,
        String imageUrl,
        Long price,
        String brand,
        LocalDate purchaseDate
) {
}
