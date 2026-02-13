package com.yush.mycloset.global.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.yush.mycloset.common.DbCleaner;
import com.yush.mycloset.common.TestClockHolder;
import com.yush.mycloset.global.domain.ClockHolder;
import com.yush.mycloset.global.dto.request.FileUploadRequest;
import com.yush.mycloset.global.dto.response.FileUploadResponse;
import com.yush.mycloset.global.security.JwtProvider;
import com.yush.mycloset.user.domain.User;
import com.yush.mycloset.user.infrastructure.UserRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FileUploadControllerTest {

    private final ClockHolder testClock = new TestClockHolder(LocalDateTime.now());

    @LocalServerPort
    private int port;

    @Autowired
    private DbCleaner dbCleaner;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtProvider jwtProvider;

    private User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dbCleaner.clean();

        user = userRepository.save(new User("유저1", "user@gmail.com", "1234!", testClock));
        accessToken = jwtProvider.createToken(user.getId(), user.getEmail());
    }

    @AfterEach
    void down() {
        dbCleaner.clean();
    }

    @Test
    void 파일_업로드_URL을_생성한다() {
        // given
        FileUploadRequest request = new FileUploadRequest("profile.jpg", "image/jpeg");

        // when
        JsonPath jsonPath = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(request)
                .when().post("/api/v1/upload")
                .then().log().all()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .jsonPath();

        FileUploadResponse fileUploadResponse = jsonPath.getObject("data", FileUploadResponse.class);

        // then
        assertAll(
                () -> assertThat(fileUploadResponse).isNotNull(),
                () -> assertThat(fileUploadResponse.presignedUrl()).isNotBlank(),
                () -> assertThat(fileUploadResponse.fileUrl()).isNotBlank()
        );
    }
}
