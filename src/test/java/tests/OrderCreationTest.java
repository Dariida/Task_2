package tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import models.Order;
import models.User;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import steps.BaseSteps;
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
    @DisplayName("Создание заказа без авторизации (успех)")
    @Description("Фактическое поведение: сервер позволяет создать заказ без токена. По документации должно быть 401 — баг на стенде")
    public void createOrderUnauthorizedTest() {
        Order order = new Order(ingredientIds);
        var resp = createOrderUnauthorized(order);
        resp.then()
                .statusCode(401)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и валидными ингредиентами")
    @Description("Проверка успешного создания заказа авторизованным пользователем")
    public void createOrderAuthorizedWithIngredientsTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = extractToken(createResp);

        Order order = new Order(ingredientIds);
        var resp = createOrderAuthorized(token, order);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов")
    @Description("Ошибка 400 при отсутствии ингредиентов")
    public void createOrderAuthorizedWithoutIngredientsTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = extractToken(createResp);

        Order order = new Order(Collections.emptyList());
        var resp = createOrderAuthorized(token, order);
        resp.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации без ингредиентов")
    @Description("Ошибка 400 — ингредиенты не переданы, проверка авторизации не происходит")
    public void createOrderUnauthorizedWithoutIngredientsTest() {
        Order order = new Order(Collections.emptyList());
        var resp = createOrderUnauthorized(order);
        resp.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и неверным хешем ингредиента")
    @Description("Ошибка 500 при невалидном хеше")
    public void createOrderAuthorizedInvalidHashTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = extractToken(createResp);

        List<String> invalidHash = List.of(getInvalidHash());
        Order order = new Order(invalidHash);
        var resp = createOrderAuthorized(token, order);
        resp.then()
                .statusCode(500);
    }

    @Test
    @DisplayName("Создание заказа без авторизации с неверным хешем ингредиента")
    @Description("Ошибка 500 — сервер не проверяет авторизацию при невалидном ингредиенте, отдаёт ошибку сервера")
    public void createOrderUnauthorizedInvalidHashTest() {
        Order order = new Order(List.of(getInvalidHash()));
        var resp = createOrderUnauthorized(order);
        resp.then()
                .statusCode(500);
    }

    @AfterEach
    public void tearDown() {
        if (token != null) {
            deleteUser(token);
        }
    }

    @AfterAll
    public static void classCleanup() {
        BaseSteps.cleanupUsers();
    }
}