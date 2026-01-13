package com.yush.mycloset.item.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.dto.event.ItemDeleteEvent;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.response.ItemCreateResponse;
import com.yush.mycloset.item.dto.response.ItemResponse;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;
    private final ClockHolder clockHolder;
    private final ApplicationEventPublisher eventPublisher;

    // 추후에 특정 유저의 모든 아이템을 검색하도록 변경해야함.
    public List<ItemResponse> getAllItems() {
        List<Item> items = itemRepository.findAll();

        return items.stream()
                .map(ItemResponse::of)
                .toList();
    }

    // 추후에 특정 유저의 아이템을 검색하도록 변경해야함.
    public List<ItemResponse> getItemsByCategory(String inputCategory) {
        Category category = Category.from(inputCategory);

        List<Item> items = itemRepository.findAllByCategory(category);

        return items.stream()
                .map(ItemResponse::of)
                .toList();
    }

    // 추후에 특정 유저의 아이템을 검색하도록 변경해야함.
    public List<ItemResponse> getRecentItems(Pageable pageable) {
        Page<Item> items = itemRepository.findAll(pageable);

        return items.getContent().stream()
                .map(ItemResponse::of)
                .toList();
    }

    @Transactional
    public ItemCreateResponse createItem(ItemCreateRequest request) {
        Category category = Category.from(request.category());
        Item item = new Item(request.name(), category, request.imageUrl(), request.price(), request.brand(),
                request.purchaseDate(), clockHolder);

        Item savedItem = itemRepository.save(item);

        return ItemCreateResponse.of(savedItem);
    }

    @Transactional
    public void deleteItem(Long id) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND));

        itemRepository.delete(item);
        eventPublisher.publishEvent(new ItemDeleteEvent(item.getId()));
    }

    @Transactional
    public void deleteOutfitItem(Long itemId) {
        
    }
}
