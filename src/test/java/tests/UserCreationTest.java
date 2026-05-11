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

public class UserCreationTest extends UserSteps {
    private User user;
    private String token;

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешного создания нового уникального пользователя")
    public void createUniqueUserTest() {
        user = DataGenerator.getRandomUser();
        var resp = createUserWithToken(user);
        resp.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
        token = extractToken(resp);
    }

    @Test
    @DisplayName("Создание уже существующего пользователя")
    @Description("Проверка ошибки при попытке создать пользователя, который уже зарегистрирован")
    public void createExistingUserTest() {
        user = DataGenerator.getExistingUser();
        // Создаём пользователя в первый раз и сохраняем токен для очистки
        var firstResp = createUser(user);
        if (firstResp.statusCode() == 200) {
            String createdToken = extractToken(firstResp);
            if (createdToken != null) {
                createdUserTokens.add(createdToken);
            }
        }
        // Второй вызов с теми же данными должен вернуть 403
        var secondResp = createUser(user);
        secondResp.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля (email)")
    @Description("Проверка ошибки при создании пользователя без email")
    public void createUserWithoutEmailTest() {
        user = new User(null, "pass123", "NoEmail" + System.currentTimeMillis());
        var resp = createUser(user);
        resp.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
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