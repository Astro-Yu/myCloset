package com.yush.mycloset.outfit.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.domain.OutfitItem;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsDeleteRequest;
import com.yush.mycloset.outfit.dto.request.OutfitUpdateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
import com.yush.mycloset.outfit.dto.response.OutfitUpdateResponse;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutfitService {

    private final OutfitRepository outfitRepository;
    private final ItemRepository itemRepository;
    private final ClockHolder clockHolder;

    @Transactional
    public OutfitCreateResponse createOutfit(OutfitCreateRequest request, Long userId) {
        List<Long> requestedItemIds = request.itemIds();
        List<Item> foundItems = itemRepository.findAllById(requestedItemIds);

        if (foundItems.size() != requestedItemIds.size()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
        }

        Outfit outfit = new Outfit(request.name(), userId, request.imageUrl(), clockHolder);
        Outfit savedOutfit = outfitRepository.save(outfit);

        savedOutfit.addOutfitItems(requestedItemIds);

        return OutfitCreateResponse.from(savedOutfit);
    }

    public List<OutfitResponse> getAllOutfits(Long userId) {
        List<Outfit> outfits = outfitRepository.findAllWithOutfitItems(userId);

        Set<Long> itemIds = outfits.stream().
                flatMap(outfit -> outfit.getOutfitItems().stream())
                .map(OutfitItem::getItemId)
                .collect(Collectors.toSet());

        List<Item> items = itemRepository.findAllById(itemIds);

        Map<Long, Item> itemMap = items.stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        return outfits.stream()
                .map(outfit -> OutfitResponse.of(outfit, itemMap))
                .toList();
    }

    public OutfitResponse getOutfit(Long id) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.OUTFIT_NOT_FOUND));

        Set<Long> itemIds = outfit.getOutfitItems().stream()
                .map(OutfitItem::getItemId)
                .collect(Collectors.toSet());

        List<Item> items = itemRepository.findAllById(itemIds);

        Map<Long, Item> itemMap = items.stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        return OutfitResponse.of(outfit, itemMap);
    }

    public List<OutfitResponse> getRecentOutfits(Pageable pageable, Long userId) {
        Page<Outfit> outfitPage = outfitRepository.findByUserId(userId, pageable);
        List<Outfit> outfits = outfitPage.getContent();

        Set<Long> itemIds = outfits.stream()
                .flatMap(o -> o.getOutfitItems().stream())
                .map(OutfitItem::getItemId)
                .collect(Collectors.toSet());

        Map<Long, Item> itemMap = itemRepository.findAllById(itemIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        return outfits.stream()
                .map(outfit -> OutfitResponse.of(outfit, itemMap))
                .toList();
    }

    @Transactional
    public void deleteOutfit(Long id, Long userId) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.OUTFIT_NOT_FOUND));

        validateOwner(outfit, userId);

        outfit.clearAllItems();
        outfitRepository.deleteById(id);
    }

    @Transactional
    public OutfitUpdateResponse updateOutfit(OutfitUpdateRequest request, Long id, Long userId) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.OUTFIT_NOT_FOUND));

        validateOwner(outfit, userId);

        outfit.update(request.name(), request.imageUrl(), clockHolder);

        return OutfitUpdateResponse.from(outfit);
    }

    @Transactional
    public OutfitUpdateResponse updateOutfitItems(OutfitItemsCreateRequest request, Long id, Long userId) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.OUTFIT_NOT_FOUND));

        validateOwner(outfit, userId);

        List<Long> requestedItemIds = request.itemIds();
        List<Item> foundItems = itemRepository.findAllById(requestedItemIds);

        if (foundItems.size() != requestedItemIds.size()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
        }

        outfit.addOutfitItems(requestedItemIds);

        return OutfitUpdateResponse.from(outfit);
    }

    // TODO: N+1 문제
    @Transactional
    public void deleteOutfitItems(OutfitItemsDeleteRequest request, Long id, Long userId) {
        Outfit outfit = outfitRepository.findByIdWithOutfitItems(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.OUTFIT_NOT_FOUND));

        validateOwner(outfit, userId);

        List<Long> requestedItemIds = request.itemIds();

        outfit.deleteOutfitItems(requestedItemIds);
    }

    private void validateOwner(Outfit outfit, Long userId) {
        if (!outfit.isOwner(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }
}
