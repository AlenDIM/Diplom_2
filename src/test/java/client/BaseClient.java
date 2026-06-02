package client;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public class BaseClient extends RestAssuredConfig {

    protected RequestSpecification getBaseSpec() {
        return RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json");
    }
}