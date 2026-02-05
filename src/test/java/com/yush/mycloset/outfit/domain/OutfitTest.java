package com.yush.mycloset.outfit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import java.time.LocalDateTime;
import java.util.List;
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
        Long userId = 1L;

        // when
        Outfit outfit = new Outfit(name, userId, imageUrl, clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo(name),
                () -> assertThat(outfit.getImageUrl()).isEqualTo(imageUrl),
                () -> assertThat(outfit.getUserId()).isEqualTo(userId),
                () -> assertThat(outfit.getCreatedAt()).isEqualTo(clockHolder.now())
        );
    }

    @ParameterizedTest @ValueSource(strings = {"", " "})
    void 이름이_비어있거나_공백이면_예외가_발생한다(String invalidName) {
        // when & then
        assertThatThrownBy(() -> new Outfit(invalidName, 1L, "url", clockHolder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이름은 비어있을 수 없습니다.");
    }

    @Test
    void 코디에_아이템을_추가한다() {
        // given
        Outfit outfit = new Outfit("OOTD", 1L, null, clockHolder);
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
        Outfit outfit = new Outfit("OOTD", 1L, null, clockHolder);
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
        Outfit outfit = new Outfit("OOTD", 1L, null, clockHolder);
        outfit.addOutfitItems(List.of(1L));

        // when
        outfit.deleteOutfitItem(999L);

        // then
        assertThat(outfit.hasOutfitItem(1L)).isTrue();
    }

    @Test
    void 코디에_아이템이_포함되어_있는지_확인한다() {
        // given
        Outfit outfit = new Outfit("출근룩", 1L, null, clockHolder);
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
        Outfit outfit = new Outfit("여행룩", 1L, null, clockHolder);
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

    @Test
    void 코디_주인인지_확인한다() {
        // given
        Long ownerId = 1L;
        Long otherUserId = 2L;
        Outfit outfit = new Outfit("내 코디", ownerId, null, clockHolder);

        // when & then
        assertAll(
                () -> assertThat(outfit.isOwner(ownerId)).isTrue(),
                () -> assertThat(outfit.isOwner(otherUserId)).isFalse()
        );
    }

    @Test
    void 코디_이름만_업데이트한다() {
        // given
        Outfit outfit = new Outfit("기존 이름", 1L, "기존 이미지", clockHolder);
        String newName = "새로운 이름";

        // when
        outfit.update(newName, null, clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo(newName),
                () -> assertThat(outfit.getImageUrl()).isEqualTo("기존 이미지")
        );
    }

    @Test
    void 코디_이미지_URL만_업데이트한다() {
        // given
        Outfit outfit = new Outfit("기존 이름", 1L, "기존 이미지", clockHolder);
        String newImageUrl = "새로운 이미지";

        // when
        outfit.update(null, newImageUrl, clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo("기존 이름"),
                () -> assertThat(outfit.getImageUrl()).isEqualTo(newImageUrl)
        );
    }

    @Test
    void 코디_이름과_이미지_URL_모두_업데이트한다() {
        // given
        Outfit outfit = new Outfit("기존 이름", 1L, "기존 이미지", clockHolder);
        String newName = "새로운 이름";
        String newImageUrl = "새로운 이미지";

        // when
        outfit.update(newName, newImageUrl, clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo(newName),
                () -> assertThat(outfit.getImageUrl()).isEqualTo(newImageUrl)
        );
    }

    @Test
    void 코디_업데이트시_유효하지_않은_이름과_이미지_URL은_무시된다() {
        // given
        Outfit outfit = new Outfit("기존 이름", 1L, "기존 이미지", clockHolder);

        // when
        outfit.update("", "", clockHolder);

        // then
        assertAll(
                () -> assertThat(outfit.getName()).isEqualTo("기존 이름"),
                () -> assertThat(outfit.getImageUrl()).isEqualTo("기존 이미지")
        );
    }

    @Test
    void 코디에서_여러_아이템을_삭제한다() {
        // given
        Outfit outfit = new Outfit("OOTD", 1L, null, clockHolder);
        outfit.addOutfitItems(List.of(1L, 2L, 3L, 4L));

        List<Long> itemIdsToDelete = List.of(2L, 4L);

        // when
        outfit.deleteOutfitItems(itemIdsToDelete);

        // then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(1L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(2L)).isFalse(),
                () -> assertThat(outfit.hasOutfitItem(3L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(4L)).isFalse()
        );
    }

    @Test
    void 코디에서_일부_아이템만_삭제하고_나머지는_무시한다() {
        // given
        Outfit outfit = new Outfit("OOTD", 1L, null, clockHolder);
        outfit.addOutfitItems(List.of(1L, 2L, 3L));

        List<Long> itemIdsToDelete = List.of(2L, 99L, 100L); // 99L, 100L are non-existent

        // when
        outfit.deleteOutfitItems(itemIdsToDelete);

        // then
        assertAll(
                () -> assertThat(outfit.hasOutfitItem(1L)).isTrue(),
                () -> assertThat(outfit.hasOutfitItem(2L)).isFalse(),
                () -> assertThat(outfit.hasOutfitItem(3L)).isTrue()
        );
    }
}
