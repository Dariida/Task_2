package utils;

import models.User;

import java.util.Random;

public class DataGenerator {

    private static final Random random = new Random();

    public static User getRandomUser() {
        int id = random.nextInt(1000000);
        return new User(
                "user" + id + "@test.ru",
                "pass" + random.nextInt(10000),
                "Name" + random.nextInt(1000)
        );
    }

    public static User getExistingUser() {
        return new User("existing@test.ru", "pass123", "Existing");
    }

    public static User getWrongLoginUser() {
        return new User("wrong@test.ru", "wrongPass", "Wrong");
    }

    public static User getUpdatedUser() {
        return new User(
                "updated" + random.nextInt(1000) + "@test.ru",
                "newPass" + random.nextInt(100),
                "NewName" + random.nextInt(100)
        );
    }
}
