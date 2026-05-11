package tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import steps.BaseSteps;
import steps.OrderSteps;
import steps.UserSteps;
import models.Order;
import models.User;
import utils.DataGenerator;

import java.util.List;

import static org.hamcrest.Matchers.*;

public class OrderHistoryTest extends OrderSteps {
    private final UserSteps userSteps = new UserSteps();
    private User user;
    private String token;
    private List<String> ingredientIds;

    @BeforeEach
    public void prepareIngredients() {
        ingredientIds = getIngredientIds();
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Проверка успешного получения списка заказов авторизованным пользователем")
    public void getOrdersAuthorizedTest() {
        user = DataGenerator.getRandomUser();
        var createResp = userSteps.createUserWithToken(user);
        token = extractToken(createResp);

        Order order = new Order(ingredientIds);
        createOrderAuthorized(token, order);

        var resp = getOrdersAuthorized(token);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    @Description("Проверка ошибки при попытке получить заказы без авторизации")
    public void getOrdersUnauthorizedTest() {
        var resp = getOrdersUnauthorized();
        resp.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @AfterEach
    public void tearDown() {
        if (token != null) deleteUser(token);
    }

    @AfterAll
    public static void classCleanup() {
        BaseSteps.cleanupUsers();
    }
}