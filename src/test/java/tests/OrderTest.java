package tests;

import client.OrderClient;
import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Order;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TestDataGenerator;

import java.util.Collections;
import java.util.List;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("Создание заказа")
public class OrderTest {

    private final OrderClient orderClient = new OrderClient();
    private final UserClient userClient = new UserClient();
    private String accessToken;
    private User user;
    private List<String> validIngredientIds;

    @Before
    public void setUp() {
        Response ingredientsResponse = orderClient.getIngredients();
        validIngredientIds = ingredientsResponse.jsonPath().getList("data._id");

        if (validIngredientIds == null || validIngredientIds.size() < 2) {
            throw new IllegalStateException("API не вернуло достаточно ингредиентов.");
        }

        user = TestDataGenerator.generateRandomUser();
        Response createUserResponse = userClient.createUser(user);
        accessToken = createUserResponse.jsonPath().getString("accessToken");
    }

    @Test
    @Step("Создание заказа с авторизацией – 200 OK")
    @Description("Авторизованный пользователь с валидными ингредиентами получает успешный ответ с номером заказа")
    public void createOrderWithAuthShouldReturnSuccess() {
        Order order = new Order(validIngredientIds.subList(0, 2));
        Response response = orderClient.createOrderWithAuth(order, accessToken);

        assertEquals(SC_OK, response.statusCode());
        assertThat(response.jsonPath().getBoolean("success"), is(true));
        assertThat(response.jsonPath().getInt("order.number"), greaterThan(0));
    }

    @Test
    @Step("Создание заказа без авторизации – 401 Unauthorized (по документации)")
    @Description("Неавторизованный пользователь не может создать заказ – ожидается 401 и сообщение")
    public void createOrderWithoutAuthShouldReturnUnauthorized() {
        Order order = new Order(validIngredientIds.subList(0, 2));
        Response response = orderClient.createOrder(order);

        assertEquals(SC_UNAUTHORIZED, response.statusCode());
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }

    @Test
    @Step("Создание заказа без ингредиентов – 400 Bad Request")
    @Description("Пустой список ингредиентов вызывает ошибку 400 с сообщением")
    public void createOrderWithoutIngredientsShouldReturnError() {
        Order order = new Order(Collections.emptyList());
        Response response = orderClient.createOrder(order);

        assertEquals(SC_BAD_REQUEST, response.statusCode());
        assertEquals("Ingredient ids must be provided", response.jsonPath().getString("message"));
    }

    @Test
    @Step("Создание заказа с неверным хешем ингредиента – 500 Internal Server Error")
    @Description("Передача несуществующего ID ингредиента приводит к ошибке сервера 500")
    public void createOrderWithWrongIngredientHashShouldReturnError() {
        Order order = new Order(Collections.singletonList("wrong_hash"));
        Response response = orderClient.createOrder(order);

        assertEquals(SC_INTERNAL_SERVER_ERROR, response.statusCode());
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }
}