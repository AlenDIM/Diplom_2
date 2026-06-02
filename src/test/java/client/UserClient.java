package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.LoginData;
import model.User;

import static io.restassured.RestAssured.given;

public class UserClient extends BaseClient {

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .spec(getBaseSpec())
                .body(user)
                .post(Endpoints.REGISTER);
    }

    @Step("Логин пользователя")
    public Response loginUser(LoginData loginData) {
        return given()
                .spec(getBaseSpec())
                .body(loginData)
                .post(Endpoints.LOGIN);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .delete(Endpoints.USER);
    }
}