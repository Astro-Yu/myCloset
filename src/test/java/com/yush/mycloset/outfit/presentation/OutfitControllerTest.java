package com.yush.mycloset.outfit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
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

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class OutfitControllerTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @LocalServerPort
    private int port;

    @Autowired
    private OutfitRepository outfitRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private DbCleaner dbCleaner;

    private List<Long> itemIds;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dbCleaner.clean();
        Item itemTop = new Item("상의", Category.TOP, testClock);
        Item itemBottom = new Item("하의", Category.BOTTOM, testClock);
        Item itemShoes = new Item("신발", Category.SHOES, testClock);
        List<Item> items = itemRepository.saveAll(List.of(itemTop, itemShoes, itemBottom));

        itemIds = items.stream()
                .map(Item::getId)
                .toList();
    }

    @AfterEach
    void down() {
        dbCleaner.clean();
    }

    @Test
    void createOutfit() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds);

        // when
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        Long outfitId = response.id();

        // then
        Outfit savedOutfit = outfitRepository.findById(outfitId).orElseThrow();

        assertThat(savedOutfit.getName()).isEqualTo("데이트룩");
    }

    @Test
    void getOutfits() {
        // given
        OutfitCreateRequest request1 = new OutfitCreateRequest("데이트룩", itemIds);
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request1)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());

        OutfitCreateRequest request2 = new OutfitCreateRequest("캐주얼룩", itemIds.subList(0, 1));
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request2)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());

        // when
        List<OutfitResponse> outfits = RestAssured.given().log().all()
                .when().get("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getList("data", OutfitResponse.class);

        // then
        assertAll(
                () -> assertThat(outfits).hasSize(2),
                () -> assertThat(outfits.stream().map(OutfitResponse::name))
                        .containsExactlyInAnyOrder("데이트룩", "캐주얼룩")
        );
    }

    @Test
    void getOutfit() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds);
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        // when
        OutfitResponse outfitResponse = RestAssured.given().log().all()
                .when().get("/api/v1/outfits/" + response.id())
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitResponse.class);

        // then
        assertAll(
                () -> assertThat(outfitResponse.name()).isEqualTo("데이트룩"),
                () -> assertThat(outfitResponse.outfitItems()).hasSize(itemIds.size())
        );
    }
}
