package com.yush.mycloset.outfit.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.domain.OutfitItem;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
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
    public OutfitCreateResponse createOutfit(OutfitCreateRequest request) {
        List<Long> requestedItemIds = request.itemIds();
        List<Item> foundItems = itemRepository.findAllById(requestedItemIds);

        if (foundItems.size() != requestedItemIds.size()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
        }

        Outfit outfit = new Outfit(request.name(), clockHolder);
        Outfit savedOutfit = outfitRepository.save(outfit);

        savedOutfit.updateOutfitItems(requestedItemIds);

        return OutfitCreateResponse.from(savedOutfit);
    }

    // 추후에 유저 아이디를 받아서 특정 유저의 코디만 검색해야 함
    public List<OutfitResponse> getAllOutfits() {
        List<Outfit> outfits = outfitRepository.findAllWithOutfitItems();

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
}
