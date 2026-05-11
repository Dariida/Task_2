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

import static org.hamcrest.Matchers.equalTo;

public class UserLoginTest extends UserSteps {
    private User user;
    private String token;

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("Проверка успешной авторизации зарегистрированного пользователя")
    public void loginExistingUserTest() {
        user = DataGenerator.getRandomUser();
        var createResp = createUserWithToken(user);
        token = extractToken(createResp);

        var loginResp = login(user);
        loginResp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Проверка ошибки при авторизации с неверными учётными данными")
    public void loginWrongCredentialsTest() {
        user = DataGenerator.getWrongLoginUser();
        var resp = login(user);
        resp.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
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