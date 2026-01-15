package com.yush.mycloset.auth.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.auth.dto.request.LoginRequest;
import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.security.JwtProvider;
import com.yush.mycloset.user.dto.request.UserCreateRequest;
import com.yush.mycloset.user.dto.response.UserCreateResponse;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.time.LocalDateTime;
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
public class AuthControllerTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @LocalServerPort
    private int port;

    @Autowired
    private DbCleaner dbCleaner;

    @Autowired
    private JwtProvider jwtProvider;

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
    void login() {
        // given
        String email = "yush@example.com";
        String password = "password123";
        UserCreateRequest request = new UserCreateRequest("yush", email, password);

        UserCreateResponse response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/v1/users")
                .then().log().all()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .jsonPath()
                .getObject("data", UserCreateResponse.class);

        // when & then
        LoginRequest loginRequest = new LoginRequest(email, password);

        String accessToken = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when().post("/api/v1/auth/login")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath()
                .getString("data.accessToken");

        Long extractedId = jwtProvider.getUserId(accessToken);
        String extractedEmail = jwtProvider.getUsername(accessToken);

        assertAll(
                () -> assertThat(extractedEmail).isEqualTo(email),
                () -> assertThat(extractedId).isEqualTo(response.id())
        );
    }
}
