package com.yush.mycloset.user.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.user.dto.request.UserCreateRequest;
import com.yush.mycloset.user.dto.response.UserCreateResponse;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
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
class UserControllerTest {

    @LocalServerPort
    private int port;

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
    void createUser() {
        // given
        UserCreateRequest request = new UserCreateRequest("yush", "yush@example.com", "password123");

        // when
        UserCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/users")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", UserCreateResponse.class);

        // then
        assertThat(response.id()).isNotNull();
    }
}