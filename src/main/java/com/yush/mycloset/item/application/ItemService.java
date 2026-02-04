package com.yush.mycloset.item.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.dto.event.ItemDeleteEvent;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.request.ItemUpdateRequest;
import com.yush.mycloset.item.dto.response.ItemCreateResponse;
import com.yush.mycloset.item.dto.response.ItemResponse;
import com.yush.mycloset.item.dto.response.ItemUpdateResponse;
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

    public List<ItemResponse> getAllItems(Long userId) {
        List<Item> items = itemRepository.findByUserId(userId);

        return items.stream()
                .map(ItemResponse::of)
                .toList();
    }

    public List<ItemResponse> getItemsByCategory(String inputCategory, Long userId) {
        Category category = Category.from(inputCategory);
        List<Item> items = itemRepository.findAllByCategoryAndUserId(category, userId);

        return items.stream()
                .map(ItemResponse::of)
                .toList();
    }

    public List<ItemResponse> getRecentItems(Pageable pageable, Long userId) {
        Page<Item> items = itemRepository.findByUserId(userId, pageable);

        return items.getContent().stream()
                .map(ItemResponse::of)
                .toList();
    }

    @Transactional
    public ItemCreateResponse createItem(ItemCreateRequest request, Long userId) {
        Category category = Category.from(request.category());
        Item item = new Item(request.name(), category, request.imageUrl(), request.price(), request.brand(),
                request.purchaseDate(), clockHolder, userId);

        Item savedItem = itemRepository.save(item);

        return ItemCreateResponse.of(savedItem);
    }

    @Transactional
    public void deleteItem(Long id, Long userId) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND));

        validateUser(item, userId);

        itemRepository.delete(item);
        eventPublisher.publishEvent(new ItemDeleteEvent(item.getId()));
    }

    @Transactional
    public ItemUpdateResponse updateItem(ItemUpdateRequest request, Long id, Long userId) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND));

        validateUser(item, userId);

        Category category = Category.from(request.category());
        item.update(request.name(), category, request.imageUrl(), request.price(), request.brand(),
                request.purchaseDate(), clockHolder);

        return null;
    }

    private void validateUser(Item item, Long userId) {
        if (!item.isOwner(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }
}
