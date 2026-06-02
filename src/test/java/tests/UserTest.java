package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.LoginData;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TestDataGenerator;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@DisplayName("Позитивные сценарии пользователя")
public class UserTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;
    private User user;

    @Before
    public void setUp() {
        user = TestDataGenerator.generateRandomUser();
        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @Test
    @Step("Создание уникального пользователя – 200 OK")
    @Description("Регистрация нового пользователя с уникальным email возвращает статус 200 и токен")
    public void createUniqueUserShouldReturnSuccess() {
        User newUser = TestDataGenerator.generateRandomUser();
        Response response = userClient.createUser(newUser);
        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.jsonPath().getString("accessToken"));
        String token = response.jsonPath().getString("accessToken");
        if (token != null) userClient.deleteUser(token);
    }

    @Test
    @Step("Создание дублирующего пользователя – 403 Forbidden")
    @Description("Попытка создать пользователя с уже существующим email возвращает ошибку 403")
    public void createDuplicateUserShouldReturnError() {
        Response secondResponse = userClient.createUser(user);
        assertEquals(SC_FORBIDDEN, secondResponse.statusCode());
        assertEquals("User already exists", secondResponse.jsonPath().getString("message"));
    }

    @Test
    @Step("Авторизация существующего пользователя – 200 OK")
    @Description("Вход с правильным email и паролем возвращает статус 200 и токены")
    public void loginUserShouldReturnSuccess() {
        LoginData loginData = new LoginData(user.getEmail(), user.getPassword());
        Response response = userClient.loginUser(loginData);
        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.jsonPath().getString("accessToken"));
        assertNotNull(response.jsonPath().getString("refreshToken"));
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }
}