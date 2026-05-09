package tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import models.Order;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;
import steps.UserSteps;
import utils.DataGenerator;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class OrderCreationTest extends OrderSteps {
    private final UserSteps userSteps = new UserSteps();
    private User user;
    private String token;
    private List<String> ingredientIds;

    @BeforeEach
    public void setUp() {
        ingredientIds = getIngredientIds();
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка успешного создания заказа авторизованным пользователем")
    public void createOrderAuthorizedTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = userSteps.extractToken(createResp);

        Order order = new Order(ingredientIds);
        var resp = createOrderAuthorized(token, order);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка создания заказа неавторизованным пользователем")
    public void createOrderUnauthorizedTest() {
        Order order = new Order(ingredientIds);
        var resp = createOrderUnauthorized(order);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверка создания заказа с валидными ингредиентами")
    public void createOrderWithIngredientsTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = userSteps.extractToken(createResp);

        Order order = new Order(ingredientIds);
        var resp = createOrderAuthorized(token, order);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        Order order = new Order(Collections.emptyList());
        var resp = createOrderUnauthorized(order);
        resp.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверка ошибки 500 при передаче невалидного хеша ингредиента")
    public void createOrderInvalidHashTest() {
        List<String> invalidHash = List.of(getInvalidHash());
        Order order = new Order(invalidHash);
        var resp = createOrderUnauthorized(order);
        resp.then().statusCode(500);
    }

    @AfterEach
    public void tearDown() {
        if (token != null) userSteps.deleteUser(token);
    }
}