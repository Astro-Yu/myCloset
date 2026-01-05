package com.yush.mycloset.item.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.response.ItemResponse;
import com.yush.mycloset.item.infrastructure.ItemRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ItemControllerTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @LocalServerPort
    private int port;

    @Autowired
    private ItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void getItems() {
        // given
        Item itemTop = new Item("상의", Category.TOP, testClock);
        Item itemBottom = new Item("하의", Category.BOTTOM, testClock);
        Item itemShoes = new Item("신발", Category.SHOES, testClock);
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
    void createItem() {
        // given
        ItemCreateRequest request = new ItemCreateRequest("무탠다드 니트", "TOP", "무탠다드");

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
        Item item = itemRepository.save(new Item("하하", Category.TOP, testClock));

        // when & then
        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .when().delete("/api/v1/items/" + item.getId())
                .then().log().all()
                .statusCode(HttpStatus.NO_CONTENT.value());
    }
}
