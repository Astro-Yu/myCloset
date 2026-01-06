package com.yush.mycloset.outfit.application;

import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import java.util.List;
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
}
