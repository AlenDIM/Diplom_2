package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TestDataGenerator;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@DisplayName("Создание пользователя")
public class UserTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;
    private User user;
    private String secondUserToken;
    @Before
    public void setUp() {
        user = TestDataGenerator.generateRandomUser();
        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание уникального пользователя – 200 OK")
    @Description("Регистрация нового пользователя с уникальным email возвращает токен и данные")
    public void createUniqueUserShouldReturnSuccess() {
        User newUser = TestDataGenerator.generateRandomUser();
        Response response = userClient.createUser(newUser);
        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.jsonPath().getString("accessToken"));
        secondUserToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание дублирующего пользователя – 403 Forbidden")
    @Description("Попытка создать пользователя с уже существующим email возвращает ошибку 403")
    public void createDuplicateUserShouldReturnError() {
        Response secondResponse = userClient.createUser(user);
        assertEquals(SC_FORBIDDEN, secondResponse.statusCode());
        assertEquals("User already exists", secondResponse.jsonPath().getString("message"));
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
        if (secondUserToken != null) {
            userClient.deleteUser(secondUserToken);
        }
    }
}