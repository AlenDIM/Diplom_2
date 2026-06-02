package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import utils.TestDataGenerator;

import java.util.Arrays;
import java.util.Collection;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(Parameterized.class)
@DisplayName("Создание пользователя с отсутствующими полями")
public class UserCreationMissingFieldsTest {

    private final User user;

    public UserCreationMissingFieldsTest(String missingField, User user) {
        this.user = user;
    }

    @Parameterized.Parameters(name = "Отсутствует поле: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {"email", new User(null, TestDataGenerator.generateValidPassword(), TestDataGenerator.generateUserName())},
                {"password", new User(TestDataGenerator.generateUniqueEmail(), null, TestDataGenerator.generateUserName())},
                {"name", new User(TestDataGenerator.generateUniqueEmail(), TestDataGenerator.generateValidPassword(), null)}
        });
    }

    @Test
    @Description("При регистрации без обязательного поля возвращается 403 Forbidden с сообщением о необходимости всех полей")
    public void createUserWithMissingFieldShouldReturn403() {
        UserClient userClient = new UserClient();
        Response response = userClient.createUser(user);

        assertEquals(SC_FORBIDDEN, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
    }
}