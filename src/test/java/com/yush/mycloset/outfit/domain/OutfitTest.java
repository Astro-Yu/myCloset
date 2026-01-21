package com.yush.mycloset.outfit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
class OutfitTest {

    private final ClockHolder clockHolder = new TestClockHolder(LocalDateTime.now());

    @Test
    void 코디를_생성한다() {
        // given
        String name = "데일리룩";
        String imageUrl = "https://example.com/image.jpg";

        // when
        Outfit outfit = new Outfit(name, imageUrl, clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo(name),
                () -> assertThat(outfit.getImageUrl()).isEqualTo(imageUrl),
                () -> assertThat(outfit.getCreatedAt()).isEqualTo(clockHolder.now())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void 이름이_비어있거나_공백이면_예외가_발생한다(String invalidName) {
        // when & then
        assertThatThrownBy(() -> new Outfit(invalidName, "url", clockHolder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이름은 비어있을 수 없습니다.");
    }

    @Test
    void 코디에_아이템을_추가한다() {
        // given
        Outfit outfit = new Outfit("OOTD", null, clockHolder);
        List<Long> itemIds = List.of(1L, 2L, 3L);

        // when
        outfit.addOutfitItems(itemIds);

        // then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(1L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(2L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(3L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(4L)).isFalse()
        );
    }

    @Test
    void 코디에서_특정_아이템을_삭제한다() {
        // given
        Outfit outfit = new Outfit("OOTD", null, clockHolder);
        outfit.addOutfitItems(List.of(1L, 2L));

        // when
        outfit.deleteOutfitItem(1L);

        // then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(1L)).isFalse(),
                () -> assertThat(outfit.hasOutfitItem(2L)).isTrue()
        );
    }

    @Test
    void 존재하지_않는_아이템을_삭제해도_예외가_발생하지_않는다() {
        // given
        Outfit outfit = new Outfit("OOTD", null, clockHolder);
        outfit.addOutfitItems(List.of(1L));

        // when
        outfit.deleteOutfitItem(999L);

        // then
        assertThat(outfit.hasOutfitItem(1L)).isTrue();
    }

    @Test
    void 코디에_아이템이_포함되어_있는지_확인한다() {
        // given
        Outfit outfit = new Outfit("출근룩", null, clockHolder);
        outfit.addOutfitItems(List.of(10L));

        // when & then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(10L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(20L)).isFalse()
        );
    }

    @Test
    void 코디의_모든_아이템을_삭제한다() {
        // given
        Outfit outfit = new Outfit("여행룩", null, clockHolder);
        outfit.addOutfitItems(List.of(1L, 2L, 3L));

        // when
        outfit.clearAllItems();

        // then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(1L)).isFalse(),
                () -> assertThat(outfit.hasOutfitItem(2L)).isFalse(),
                () -> assertThat(outfit.hasOutfitItem(3L)).isFalse()
        );
    }
}
