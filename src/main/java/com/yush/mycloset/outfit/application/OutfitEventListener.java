package com.yush.mycloset.outfit.application;

import com.yush.mycloset.item.dto.event.ItemDeleteEvent;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutfitEventListener {

    private final OutfitRepository outfitRepository;

    @EventListener
    @Transactional
    public void handleItemDeleteEvent(ItemDeleteEvent event) {
        Long itemId = event.itemId();
        List<Outfit> outfits = outfitRepository.findAllByOutfitItems_ItemId(itemId);

        outfits.forEach(outfit -> outfit.deleteOutfitItem(itemId));
    }
}
