package com.yush.mycloset.item.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Entity
@RequiredArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Enumerated
    private Category category;

    private Long price;

    private String brand;

    private LocalDate purchaseDate;

    public Item(String name, Category category) {
        validate(name, category);
        this.name = name;
        this.category = category;
    }

    private void validate(String name, Category category) {
        validateName(name);
        validateCategory(category);
    }

    private void validateName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어있을 수 없습니다.");
        }
    }

    private void validateCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("존재하지 않는 카테고리입니다.");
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
}
