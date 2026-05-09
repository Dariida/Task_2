package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.User;

import static io.restassured.RestAssured.given;

public class UserSteps extends BaseSteps {

    @Step("Создание пользователя с сохранением токена")
    public Response createUserWithToken(User user) {
        Response resp = createUser(user);
        if (resp.statusCode() == 200) {
            String token = extractToken(resp);
            if (token != null) {
                createdUserTokens.add(token);
            }
        }
        return resp;
    }

    @Step("Авторизация пользователя")
    public Response login(User user) {
        return loginUser(user);
    }

    @Step("Обновление данных пользователя с авторизацией")
    public Response updateUserAuthorized(String accessToken, User updatedUser) {
        return given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(updatedUser)
                .patch("/api/auth/user");
    }

    @Step("Обновление данных пользователя без авторизации")
    public Response updateUserUnauthorized(User updatedUser) {
        return given()
                .header("Content-Type", "application/json")
                .body(updatedUser)
                .patch("/api/auth/user");
    }
}
