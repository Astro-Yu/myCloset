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
import jakarta.persistence.EntityManager;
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
class OutfitControllerTest {

    @Autowired
    private ClockHolder testClockHolder;

    @LocalServerPort
    private int port;

    @Autowired
    private OutfitRepository outfitRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private DbCleaner dbCleaner;

    private List<Long> itemIds;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dbCleaner.clean();
        Item itemTop = new Item("상의", Category.TOP, null, null, null, null, testClockHolder);
        Item itemBottom = new Item("하의", Category.BOTTOM, null, null, null, null, testClockHolder);
        Item itemShoes = new Item("신발", Category.SHOES, null, null, null, null, testClockHolder);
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
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);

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
        OutfitCreateRequest request1 = new OutfitCreateRequest("데이트룩", itemIds, null);
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request1)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());

        OutfitCreateRequest request2 = new OutfitCreateRequest("캐주얼룩", itemIds.subList(0, 1), null);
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
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);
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

    @Test
    void getRecentOutfits() {
        // given
        Outfit outfit1 = new Outfit("오래된 데이트룩", null, new TestClockHolder(LocalDateTime.now().minusDays(3)));
        Outfit outfit2 = new Outfit("중간 캐주얼룩", null, new TestClockHolder(LocalDateTime.now().minusDays(2)));
        Outfit outfit3 = new Outfit("최신 여행룩", null, new TestClockHolder(LocalDateTime.now().minusDays(1)));

        outfitRepository.saveAll(List.of(outfit1, outfit2, outfit3));

        // when
        List<OutfitResponse> recentOutfits = RestAssured.given().log().all()
                .queryParam("size", 2)
                .when().get("/api/v1/outfits/recent")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getList("data", OutfitResponse.class);

        // then
        assertAll(
                () -> assertThat(recentOutfits).hasSize(2),
                () -> assertThat(recentOutfits.get(0).name()).isEqualTo("최신 여행룩"),
                () -> assertThat(recentOutfits.get(1).name()).isEqualTo("중간 캐주얼룩")
        );
    }

    @Test
    void deleteOutfit() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        // when & then
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().delete("/api/v1/outfits/" + response.id())
                .then().log().all()
                .statusCode(HttpStatus.NO_CONTENT.value());

        String jpql = "SELECT count(oi) FROM outfit_items oi WHERE oi.outfit.id = :outfitId";

        Long count = em.createQuery(jpql, Long.class)
                .setParameter("outfitId", response.id())
                .getSingleResult();

        assertAll(
                () -> assertThat(outfitRepository.findById(response.id())).isEmpty(),
                () -> assertThat(count).as("부모가 삭제되면 자식 아이템들도 모두 삭제되어야 한다").isEqualTo(0L)
        );
    }
}
