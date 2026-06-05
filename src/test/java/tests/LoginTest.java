package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.LoginData;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import utils.TestDataGenerator;

import java.util.Arrays;
import java.util.Collection;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;

@DisplayName("Логин пользователя")
public class LoginTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        user = TestDataGenerator.generateRandomUser();
        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Успешный вход существующего пользователя – 200 OK")
    @Description("Правильные email и пароль возвращают токены и данные пользователя")
    public void loginWithValidCredentialsShouldReturnSuccess() {
        LoginData loginData = new LoginData(user.getEmail(), user.getPassword());
        Response response = userClient.loginUser(loginData);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.jsonPath().getString("accessToken"));
        assertNotNull(response.jsonPath().getString("refreshToken"));
        assertEquals(user.getEmail().toLowerCase(), response.jsonPath().getString("user.email"));
        assertEquals(user.getName(), response.jsonPath().getString("user.name"));
    }

    @RunWith(Parameterized.class)
    @DisplayName("Негативные сценарии логина")
    public static class LoginNegativeTest {

        private final String caseName;
        private final LoginData loginData;
        private static User validUser;
        private static String validUserToken;
        private final UserClient userClient = new UserClient();

        public LoginNegativeTest(String caseName, LoginData loginData) {
            this.caseName = caseName;
            this.loginData = loginData;
        }

        @Parameterized.Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            validUser = TestDataGenerator.generateRandomUser();
            Response createResp = new UserClient().createUser(validUser);
            validUserToken = createResp.jsonPath().getString("accessToken");

            return Arrays.asList(new Object[][]{
                    {"Неверный пароль", new LoginData(validUser.getEmail(), "wrongPassword")},
                    {"Неверный email", new LoginData("wrong_" + validUser.getEmail(), validUser.getPassword())}
            });
        }

        @Test
        @DisplayName("Авторизация с неверными данными – 401 Unauthorized")
        @Description("Попытка входа с неверным паролем или email возвращает ошибку 401")
        public void loginWithInvalidCredentialsShouldReturn401() {
            Response response = userClient.loginUser(loginData);
            assertEquals(SC_UNAUTHORIZED, response.statusCode());
            assertFalse(response.jsonPath().getBoolean("success"));
            assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
        }

        @After
        public void cleanUp() {
            if (validUserToken != null) {
                userClient.deleteUser(validUserToken);
            }
        }
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }
}
