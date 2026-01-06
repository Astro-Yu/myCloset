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
import com.yush.mycloset.outfit.dto.response.OutfitItemResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        // 1. 아웃핏과 안에 들은 아웃핏 아이템들을 다 가져옴
        List<Outfit> outfits = outfitRepository.findAllWithOutfitItems();

        // 2. 아웃핏 아이템에서 원본 아이템의 id를 뽑아옴
        Set<Long> itemIds = outfits.stream().
                flatMap(outfit -> outfit.getOutfitItems().stream())
                .map(OutfitItem::getItemId)
                .collect(Collectors.toSet());

        // 3. 원본 아이템의 정보를 가져옴
        List<Item> items = itemRepository.findAllById(itemIds);

        // 4. 조회 편하게 매핑
        Map<Long, Item> itemMap = items.stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        return outfits.stream()
                .map(outfit -> {
                    List<OutfitItemResponse> outfitItemResponses = outfit.getOutfitItems().stream()
                            .map(outfitItem -> {
                                Item item = itemMap.get(outfitItem.getItemId());

                                if (item == null) {
                                    return null;
                                }

                                return OutfitItemResponse.from(item);
                            })
                            .filter(Objects::nonNull)
                            .toList();

                    return OutfitResponse.of(outfit, outfitItemResponses);
                })
                .toList();
    }
}
