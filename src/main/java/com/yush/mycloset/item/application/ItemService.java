package com.yush.mycloset.item.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.CustomException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.response.ItemCreateResponse;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ClockHolder clockHolder;

    public ItemCreateResponse createItem(ItemCreateRequest request) {
        Category category = Category.valueOf(request.category());
        Item item = new Item(request.name(), category, clockHolder);

        Item savedItem = itemRepository.save(item);

        return ItemCreateResponse.of(savedItem);
    }

    public void delete(Long id) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.ITEM_NOT_FOUND));

        itemRepository.delete(item);
    }
}
