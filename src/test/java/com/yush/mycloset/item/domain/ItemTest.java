package com.yush.mycloset.item.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
class ItemTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @Test
    void 아이템을_생성한다() {
        // given
        String name = "청바지";
        Category category = Category.BOTTOM;
        String imageUrl = "http://image.com";
        Long price = 50000L;
        String brand = "리바이스";
        LocalDate purchaseDate = LocalDate.of(2026, 1, 1);

        // when
        Item item = new Item(name, category, imageUrl, price, brand, purchaseDate, testClock, 1L);

        // then
        assertAll(
                () -> assertThat(item.getName()).isEqualTo(name),
                () -> assertThat(item.getCategory()).isEqualTo(category),
                () -> assertThat(item.getImageUrl()).isEqualTo(imageUrl),
                () -> assertThat(item.getPrice()).isEqualTo(price),
                () -> assertThat(item.getBrand()).isEqualTo(brand),
                () -> assertThat(item.getPurchaseDate()).isEqualTo(purchaseDate)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void 아이템_이름이_비어있는_경우_예외가_발생한다(String name) {
        // when & then
        assertThatThrownBy(() -> new Item(name, Category.TOP, null, null, null, null, testClock, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이름은 비어있을 수 없습니다.");
    }

    @Test
    void 아이템_카테고리가_null인_경우_예외가_발생한다() {
        // when & then
        assertThatThrownBy(() -> new Item("상의", null, null, null, null, null, testClock, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("카테고리는 비어있을 수 없습니다.");
    }

    @Test
    void 아이템의_브랜드를_수정한다() {
        // given
        Item item = new Item("상의", Category.TOP, null, null, "구찌", null, testClock, 1L);
        String newBrand = "샤넬";

        // when
        item.updateBrand(newBrand);

        // then
        assertThat(item.getBrand()).isEqualTo(newBrand);
    }

    @Test
    void 아이템의_구매일을_수정한다() {
        // given
        Item item = new Item("상의", Category.TOP, null, null, null, LocalDate.of(2025, 1, 1), testClock, 1L);
        LocalDate newPurchaseDate = LocalDate.of(2026, 1, 1);

        // when
        item.updatePurchaseDate(newPurchaseDate);

        // then
        assertThat(item.getPurchaseDate()).isEqualTo(newPurchaseDate);
    }

    @Test
    void 아이템의_가격을_수정한다() {
        // given
        Item item = new Item("상의", Category.TOP, null, 10000L, null, null, testClock, 1L);
        Long newPrice = 20000L;

        // when
        item.updatePrice(newPrice);

        // then
        assertThat(item.getPrice()).isEqualTo(newPrice);
    }

    @Test
    void 아이템의_이미지를_수정한다() {
        // given
        Item item = new Item("상의", Category.TOP, "old-image.jpg", null, null, null, testClock, 1L);
        String newImageUrl = "new-image.jpg";

        // when
        item.updateImage(newImageUrl);

        // then
        assertThat(item.getImageUrl()).isEqualTo(newImageUrl);
    }
}

