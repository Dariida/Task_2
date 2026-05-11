package tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import models.User;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import steps.BaseSteps;
import steps.UserSteps;
import utils.DataGenerator;

import static org.hamcrest.Matchers.*;

public class UserUpdateTest extends UserSteps {
    private User user;
    private String token;

    @Test
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("Проверка успешного изменения email и имени при наличии авторизации")
    public void updateUserAuthorizedTest() {
        user = DataGenerator.getRandomUser();
        var createResp = createUserWithToken(user);
        token = extractToken(createResp);

        User updatedUser = DataGenerator.getUpdatedUser();
        var updateResp = updateUserAuthorized(token, updatedUser);
        updateResp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedUser.getEmail().toLowerCase()))
                .body("user.name", equalTo(updatedUser.getName()));
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("Проверка ошибки при попытке изменить данные без авторизации")
    public void updateUserUnauthorizedTest() {
        User updatedUser = DataGenerator.getUpdatedUser();
        var resp = updateUserUnauthorized(updatedUser);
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