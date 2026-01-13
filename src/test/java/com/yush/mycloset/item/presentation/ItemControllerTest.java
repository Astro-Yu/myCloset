package com.yush.mycloset.item.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.response.ItemResponse;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ItemControllerTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @LocalServerPort
    private int port;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private OutfitRepository outfitRepository;

    @Autowired
    private DbCleaner dbCleaner;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dbCleaner.clean();
    }

    @AfterEach
    void down() {
        dbCleaner.clean();
    }

    @Test
    void getItems() {
        // given
        Item itemTop = new Item("상의", Category.TOP, null, null, null, null, testClock);
        Item itemBottom = new Item("하의", Category.BOTTOM, null, null, null, null, testClock);
        Item itemShoes = new Item("신발", Category.SHOES, null, null, null, null, testClock);
        itemRepository.saveAll(List.of(itemTop, itemShoes, itemBottom));

        // when & then
        List<ItemResponse> responses = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().get("/api/v1/items")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getList("data", ItemResponse.class);

        assertThat(responses).hasSize(3);
    }

    @Test
    void getItemsByCategory() {
        // given
        Item itemTop = new Item("상의", Category.TOP, null, null, null, null, testClock);
        Item itemBottom = new Item("하의", Category.BOTTOM, null, null, null, null, testClock);
        Item itemShoes = new Item("신발", Category.SHOES, null, null, null, null, testClock);
        itemRepository.saveAll(List.of(itemTop, itemShoes, itemBottom));

        // when & then
        List<ItemResponse> responses = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().get("/api/v1/items?category=top")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getList("data", ItemResponse.class);

        assertAll(
                () -> assertThat(responses).hasSize(1),
                () -> assertThat(responses)
                        .extracting("name")
                        .containsExactly("상의")
        );
    }

    @Test
    void getRecentItems() {
        // given
        Item itemTop = new Item("상의", Category.TOP, null, null, null, null,
                new TestClockHolder(LocalDateTime.now().minusDays(3)));
        Item itemBottom = new Item("하의", Category.BOTTOM, null, null, null, null,
                new TestClockHolder(LocalDateTime.now().minusDays(2)));
        Item itemShoes = new Item("신발", Category.SHOES, null, null, null, null,
                new TestClockHolder(LocalDateTime.now().minusDays(1)));
        itemRepository.saveAll(List.of(itemTop, itemShoes, itemBottom));

        // when & then
        List<ItemResponse> responses = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .queryParam("page", 0)
                .queryParam("size", 2)
                .queryParam("sort", "createdAt,desc")
                .when().get("/api/v1/items/recent")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getList("data", ItemResponse.class);

        assertAll(
                () -> assertThat(responses).hasSize(2),
                () -> assertThat(responses)
                        .extracting("name")
                        .containsExactly("신발", "하의")
        );
    }

    @Test
    void createItem() {
        // given
        ItemCreateRequest request = new ItemCreateRequest("무탠다드 니트", "TOP", null, null, null, null);

        // when & then
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/items")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());
    }

    @Test
    void deleteItem() {
        // given
        Item item = itemRepository.save(new Item("하하", Category.TOP, null, null, null, null, testClock));

        // when & then
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().delete("/api/v1/items/" + item.getId())
                .then().log().all()
                .statusCode(HttpStatus.NO_CONTENT.value());
    }

    @Test
    void deleteItem_AlsoDeleteOutfitItem() {
        // given
        Item item = itemRepository.save(new Item("하하", Category.TOP, null, null, null, null, testClock));
        Outfit outfit = new Outfit("OOTD", null, testClock);
        outfit.addOutfitItems(List.of(item.getId()));
        outfitRepository.save(outfit);

        // when
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().delete("/api/v1/items/" + item.getId())
                .then().log().all()
                .statusCode(HttpStatus.NO_CONTENT.value());

        // then
        Outfit savedOutfit = outfitRepository.findByIdWithOutfitItems(outfit.getId()).orElseThrow();
        assertThat(savedOutfit.hasOutfitItem(item.getId())).isFalse();
    }
}
