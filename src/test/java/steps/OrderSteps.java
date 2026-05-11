package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Order;

import static io.restassured.RestAssured.given;

public class OrderSteps extends BaseSteps {

    @Step("Создание заказа с авторизацией")
    public Response createOrderAuthorized(String accessToken, Order order) {
        return given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(order)
                .post("/api/orders");
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderUnauthorized(Order order) {
        return given()
                .header("Content-Type", "application/json")
                .body(order)
                .post("/api/orders");
    }

    @Step("Получение заказов пользователя с авторизацией")
    public Response getOrdersAuthorized(String accessToken) {
        return given()
                .header("Authorization", "Bearer " + accessToken)
                .get("/api/orders");
    }

    @Step("Получение заказов пользователя без авторизации")
    public Response getOrdersUnauthorized() {
        return given()
                .get("/api/orders");
    }
}
