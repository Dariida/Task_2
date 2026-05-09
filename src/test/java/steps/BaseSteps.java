package steps;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.BeforeAll;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

public abstract class BaseSteps {
    protected static final String BASE_URL = "https://stellarburgers.education-services.ru";
    protected static List<String> createdUserTokens = new ArrayList<>();

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Step("Создание пользователя: {user.email}")
    public  Response createUser(User user) {
        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .post("/api/auth/register");
    }

    @Step("Логин пользователя: {user.email}")
    public  Response loginUser(User user) {
        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .post("/api/auth/login");
    }

    @Step("Извлечение accessToken из ответа")
    public  String extractToken(Response response) {
        String token = response.jsonPath().getString("accessToken");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }

    @Step("Удаление пользователя по токену")
    public  void deleteUser(String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            given()
                    .header("Authorization", "Bearer " + accessToken)
                    .delete("/api/auth/user");
        }
    }

    @Step("Получение списка ID ингредиентов")
    public  List<String> getIngredientIds() {
        Response resp = given()
                .get("/api/ingredients");
        return resp.jsonPath().getList("data._id");
    }

    @Step("Получение невалидного хеша ингредиента")
    public  String getInvalidHash() {
        return "invalid_hash_12345";
    }

    @Step("Очистка созданных пользователей")
    public static void cleanupUsers() {
        for (String token : createdUserTokens) {
            if (token != null && !token.isEmpty()) {
                given()
                        .header("Authorization", "Bearer " + token)
                        .delete("/api/auth/user");
            }
        }
        createdUserTokens.clear();
    }
}
