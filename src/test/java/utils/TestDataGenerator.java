package utils;

import net.datafaker.Faker;
import model.User;
import java.util.Locale;

public class TestDataGenerator {
    private static final Faker faker = new Faker(new Locale("ru"));

    public static String generateUniqueEmail() {
        return faker.internet().emailAddress();
    }

    public static String generateValidPassword() {
        return faker.internet().password(8, 12, true, true, true);
    }

    public static String generateUserName() {
        return faker.name().firstName();
    }

    public static User generateRandomUser() {
        return new User(generateUniqueEmail(), generateValidPassword(), generateUserName());
    }
}