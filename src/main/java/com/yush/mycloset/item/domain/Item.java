package com.yush.mycloset.item.domain;

import com.yush.mycloset.global.domain.BaseEntity;
import com.yush.mycloset.global.domain.ClockHolder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@Entity(name = "items")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString
public class Item extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(nullable = false)
    private Long userId;

    private String imageUrl;

    private Long price;

    private String brand;

    private LocalDate purchaseDate;

    public Item(String name, Category category, String imageUrl, Long price, String brand, LocalDate purchaseDate,
                ClockHolder clockHolder, Long userId) {
        validate(name, category);
        this.name = name;
        this.category = category;
        this.userId = userId;
        this.imageUrl = imageUrl;
        this.price = price;
        this.brand = brand;
        this.purchaseDate = purchaseDate;
        this.createdAt = clockHolder.now();
    }

    private void validate(String name, Category category) {
        validateName(name);
        validateCategory(category);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어있을 수 없습니다.");
        }
    }

    private void validateCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("카테고리는 비어있을 수 없습니다.");
        }
    }

    public void updateBrand(String brand) {
        this.brand = brand;
    }

    public void updatePurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public void updatePrice(Long price) {
        this.price = price;
    }

    public void updateImage(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
