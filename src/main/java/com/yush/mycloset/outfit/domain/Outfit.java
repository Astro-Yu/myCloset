package com.yush.mycloset.outfit.domain;

import com.yush.mycloset.global.domain.BaseEntity;
import com.yush.mycloset.global.domain.ClockHolder;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.StringUtils;

@Entity(name = "outfits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString(exclude = "outfitItems")
public class Outfit extends BaseEntity {

    @OneToMany(mappedBy = "outfit", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<OutfitItem> outfitItems = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Long userId;

    private String imageUrl;

    public Outfit(String name, Long userId, String imageUrl, ClockHolder clockHolder) {
        validate(name);
        this.name = name;
        this.userId = userId;
        this.imageUrl = imageUrl;
        this.createdAt = clockHolder.now();
    }

    private void validate(String name) {
        validateName(name);
    }

    private void validateName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어있을 수 없습니다.");
        }
    }

    public void addOutfitItems(List<Long> itemIds) {
        List<OutfitItem> inputOutfitItems = itemIds.stream()
                .map(itemId -> new OutfitItem(this, itemId))
                .toList();

        outfitItems.addAll(inputOutfitItems);
    }

    public void deleteOutfitItem(Long itemId) {
        outfitItems.removeIf(outfitItem -> outfitItem.getItemId().equals(itemId));
    }

    // TODO: N+1 문제
    public void deleteOutfitItems(List<Long> inputItemIds) {
        Set<Long> itemIds = new HashSet<>(inputItemIds);

        this.outfitItems.removeIf(outfitItem -> itemIds.contains(outfitItem.getItemId()));
    }

    public boolean hasOutfitItem(Long itemId) {
        return outfitItems.stream()
                .anyMatch(outfitItem -> outfitItem.getItemId().equals(itemId));
    }

    // TODO: N+1 문제 가능성 있음
    public void clearAllItems() {
        outfitItems.clear();
    }

    public boolean isOwner(Long userId) {
        return this.userId.equals(userId);
    }

    public void update(String name, String imageUrl, ClockHolder clockHolder) {
        if (StringUtils.hasText(name)) {
            this.name = name;
        }

        if (StringUtils.hasText(imageUrl)) {
            this.imageUrl = imageUrl;
        }

        this.updatedAt = clockHolder.now();
    }
}
