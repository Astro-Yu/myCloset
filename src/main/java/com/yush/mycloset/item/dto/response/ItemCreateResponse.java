package com.yush.mycloset.item.dto.response;

import com.yush.mycloset.item.domain.Item;

public record ItemCreateResponse(Long id) {

    public static ItemCreateResponse of(Item item) {
        return new ItemCreateResponse(item.getId());
    }
}
