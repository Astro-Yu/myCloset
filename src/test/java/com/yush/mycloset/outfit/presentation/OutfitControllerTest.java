package com.yush.mycloset.outfit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.security.JwtProvider;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import com.yush.mycloset.outfit.domain.Outfit;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsDeleteRequest;
import com.yush.mycloset.outfit.dto.request.OutfitUpdateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
import com.yush.mycloset.outfit.dto.response.OutfitUpdateResponse;
import com.yush.mycloset.outfit.infrastructure.OutfitRepository;
import com.yush.mycloset.user.domain.User;
import com.yush.mycloset.user.infrastructure.UserRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());
    @Autowired
    JwtProvider jwtProvider;
    @LocalServerPort
    private int port;
    @Autowired
    private ClockHolder testClockHolder;
    @Autowired
    private OutfitRepository outfitRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager em;
    @Autowired
    private DbCleaner dbCleaner;

    private List<Long> itemIds;
    private User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dbCleaner.clean();

        user = userRepository.save(new User("유저1", "user @gmail.com", "1234!", testClock));
        accessToken = jwtProvider.createToken(user.getId(), user.getEmail());

        Item itemTop = new Item("상의", Category.TOP, null, null, null, null, testClockHolder, user.getId());
        Item itemBottom = new Item("하의", Category.BOTTOM, null, null, null, null, testClockHolder, user.getId());
        Item itemShoes = new Item("신발", Category.SHOES, null, null, null, null, testClockHolder, user.getId());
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
    void 코디를_생성한다() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);

        // when
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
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
    void 특정_유저의_모든_코디를_가져온다() {
        // given
        OutfitCreateRequest request1 = new OutfitCreateRequest("데이트룩", itemIds, null);
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(request1)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());

        OutfitCreateRequest request2 = new OutfitCreateRequest("캐주얼룩", itemIds.subList(0, 1), null);
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(request2)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value());

        // when
        List<OutfitResponse> outfits = RestAssured.given().log().all()
                .header("Authorization", "Bearer " + accessToken)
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
    void 특정_ID의_코디를_가져온다() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(request)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        // when
        OutfitResponse outfitResponse = RestAssured.given().log().all()
                .header("Authorization", "Bearer " + accessToken)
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
    void 특정_유저의_최근_코디를_가져온다() {
        // given
        Outfit outfit1 = new Outfit("오래된 데이트룩", user.getId(), null,
                new TestClockHolder(LocalDateTime.now().minusDays(3)));
        Outfit outfit2 = new Outfit("중간 캐주얼룩", user.getId(), null,
                new TestClockHolder(LocalDateTime.now().minusDays(2)));
        Outfit outfit3 = new Outfit("최신 여행룩", user.getId(), null,
                new TestClockHolder(LocalDateTime.now().minusDays(1)));

        outfitRepository.saveAll(List.of(outfit1, outfit2, outfit3));

        // when
        List<OutfitResponse> recentOutfits = RestAssured.given().log().all()
                .header("Authorization", "Bearer " + accessToken)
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
    void 코디를_수정한다() {
        // given
        OutfitCreateRequest createRequest = new OutfitCreateRequest("수정 전 코디", itemIds, null);
        OutfitCreateResponse createResponse = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(createRequest)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        Long outfitId = createResponse.id();
        String newName = "수정 후 코디";
        String newUrl = "새로운 url";

        OutfitUpdateRequest updateRequest = new OutfitUpdateRequest(newName, newUrl);

        // when
        OutfitUpdateResponse updateResponse = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateRequest)
                .when().patch("/api/v1/outfits/" + outfitId)
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitUpdateResponse.class);

        // then
        Optional<Outfit> updatedOutfit = outfitRepository.findByIdWithOutfitItems(outfitId);

        assertAll(
                () -> assertThat(updatedOutfit).isPresent(),
                () -> assertThat(updateResponse.id()).isEqualTo(outfitId),
                () -> assertThat(updatedOutfit.get().getName()).isEqualTo(newName),
                () -> assertThat(updatedOutfit.get().getImageUrl()).isEqualTo(newUrl)
        );
    }

    @Test
    void 코디를_삭제한다() {
        // given
        OutfitCreateRequest request = new OutfitCreateRequest("데이트룩", itemIds, null);
        OutfitCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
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
                .header("Authorization", "Bearer " + accessToken)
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

    @Test
    void 코디에_아이템들을_추가한다() {
        // given
        OutfitCreateRequest createRequest = new OutfitCreateRequest("초기 코디", List.of(itemIds.get(0)), null);
        OutfitCreateResponse createResponse = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(createRequest)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        Long outfitId = createResponse.id();

        // Add new items
        Item newItem1 = itemRepository.save(
                new Item("새 아이템1", Category.ACCESSORY, null, null, null, null, testClockHolder, user.getId()));
        Item newItem2 = itemRepository.save(
                new Item("새 아이템2", Category.TOP, null, null, null, null, testClockHolder, user.getId()));

        OutfitItemsCreateRequest addItemsRequest = new OutfitItemsCreateRequest(
                List.of(newItem1.getId(), newItem2.getId()));

        // when
        OutfitUpdateResponse updateResponse = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(addItemsRequest)
                .when().post("/api/v1/outfits/" + outfitId + "/items")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitUpdateResponse.class);

        // then
        Outfit updatedOutfit = outfitRepository.findByIdWithOutfitItems(outfitId).orElseThrow();

        assertAll(
                () -> assertThat(updateResponse.id()).isEqualTo(outfitId),
                () -> assertThat(updatedOutfit.getOutfitItems()).hasSize(3), // 1 initial item + 2 new items
                () -> assertThat(updatedOutfit.hasOutfitItem(itemIds.get(0))).isTrue(),
                () -> assertThat(updatedOutfit.hasOutfitItem(newItem1.getId())).isTrue(),
                () -> assertThat(updatedOutfit.hasOutfitItem(newItem2.getId())).isTrue()
        );
    }

    @Test
    void 코디에서_특정_아이템들을_삭제한다() {
        // given
        OutfitCreateRequest createRequest = new OutfitCreateRequest("삭제 전 코디", itemIds, null);
        OutfitCreateResponse createResponse = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(createRequest)
                .when().post("/api/v1/outfits")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", OutfitCreateResponse.class);

        Long outfitId = createResponse.id();
        List<Long> itemsToDelete = List.of(itemIds.get(1), itemIds.get(2));
        OutfitItemsDeleteRequest deleteRequest = new OutfitItemsDeleteRequest(itemsToDelete);

        // when
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(deleteRequest)
                .when().delete("/api/v1/outfits/" + outfitId + "/items")
                .then().log().all()
                .statusCode(HttpStatus.NO_CONTENT.value());

        // then
        Outfit updatedOutfit = outfitRepository.findByIdWithOutfitItems(outfitId).orElseThrow();

        assertAll(
                () -> assertThat(updatedOutfit.getOutfitItems()).hasSize(1),
                () -> assertThat(updatedOutfit.hasOutfitItem(itemIds.get(0))).isTrue(),
                () -> assertThat(updatedOutfit.hasOutfitItem(itemIds.get(1))).isFalse(),
                () -> assertThat(updatedOutfit.hasOutfitItem(itemIds.get(2))).isFalse()
        );
    }
}
