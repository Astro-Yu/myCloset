package com.yush.mycloset.outfit.dto.request;

import java.util.List;

public record OutfitItemsCreateRequest(List<Long> itemIds) {
}
