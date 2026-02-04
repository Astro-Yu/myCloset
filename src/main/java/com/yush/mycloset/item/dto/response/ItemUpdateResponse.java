package com.yush.mycloset.item.dto.response;

import com.yush.mycloset.item.domain.Item;

public record ItemUpdateResponse(Long id) {

    public static ItemUpdateResponse of(Item item) {
        return new ItemUpdateResponse(item.getId());
    }
}
