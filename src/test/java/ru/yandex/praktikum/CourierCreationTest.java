package ru.yandex.praktikum;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

/**
 * Тестовый класс для проверки функциональности создания курьеров.
 * Содержит тесты для REST API endpoint /api/v1/courier
 */
public class CourierCreationTest {

    /** Имя курьера для тестов */
    private static final String FIRST_NAME = "Иван";

    /** Базовый URI тестового окружения */
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    /** Сообщение об ошибке при недостаточных данных */
    private static final String INSUFFICIENT_DATA_MSG = "Недостаточно данных для создания учетной записи";

    /** Сообщение об ошибке при дубликате логина */
    private static final String DUPLICATE_LOGIN_MSG = "Этот логин уже используется. Попробуйте другой.";

    /** Пароль для тестовых курьеров */
    private static final String TEST_PASSWORD = "11111";

    /** Логин текущего тестового курьера */
    private String currentTestLogin;

    /** ID текущего тестового курьера для последующего удаления */
    private String currentTestCourierId;

    /**
     * Настройка тестового окружения перед каждым тестом.
     * Устанавливает базовый URI для всех REST запросов.
     */
    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URI;
    }

    /**
     * Очистка тестовых данных после каждого теста.
     * Удаляет созданного курьера, если он был создан в тесте.
     */
    @After
    public void tearDown() {
        if (currentTestLogin != null && currentTestCourierId == null) {
            currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
        }
        if (currentTestCourierId != null) {
            deleteCourier(currentTestCourierId);
        }
    }

    /**
     * Создаёт курьера с указанными данными.
     *
     * @param login     логин курьера
     * @param password  пароль курьера
     * @param firstName имя курьера
     * @return Response от сервера
     */
    @Step("Создание курьера")
    private Response createCourier(String login, String password, String firstName) {
        Map<String, String> courier = Map.of(
                "login", login,
                "password", password,
                "firstName", firstName
        );

        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    /**
     * Получает ID курьера, отправляя логин и пароль для авторизации.
     *
     * @param login    логин курьера
     * @param password пароль курьера
     * @return ID курьера в системе как строка
     */
    @Step("Получение ID курьера через логин")
    private String getCourierId(String login, String password) {
        Map<String, String> credentials = Map.of(
                "login", login,
                "password", password
        );

        Response response = given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract().response();

        return response.jsonPath().getString("id");
    }

    /**
     * Удаляет курьера по его ID.
     *
     * @param id идентификатор курьера для удаления
     */
    @Step("Удаление курьера по ID")
    private void deleteCourier(String id) {
        if (id != null) {

            given()
                    .header("Content-type", "application/json")
                    .when()
                    .delete("/api/v1/courier/" + id)
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }

    /**
     * Тест успешного создания курьера.
     * Проверяет корректное создание курьера и возврат статуса 201.
     */
    @Test
    @DisplayName("Успешное создание курьера")
    public void testCreateCourierSuccess() {
        currentTestLogin = createLogin("HappyScooter_");

        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME).then()
                .statusCode(201)
                .body("ok", equalTo(true));

        currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест создания дубликата курьера.
     * Проверяет, что система возвращает ошибку при попытке создать курьера с существующим логином
     * и возврат статуса 409.
     */
    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void testCreateDuplicateCourier() {
        currentTestLogin = createLogin("DuplicateTest_");

        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);


        given()
                .header("Content-type", "application/json")
                .body(Map.of(
                        "login", currentTestLogin,
                        "password", "different_pass",
                        "firstName", "Илья"
                ))
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(409)
                .body("message", equalTo(DUPLICATE_LOGIN_MSG));

        currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест создания курьера без обязательного поля login.
     * Проверяет возврат ошибки 400 при отсутствии логина.
     */
    @Test
    @DisplayName("Отсутствие обязательного поля login")
    public void testCreateCourierWithoutLogin() {

        Map<String, String> courier = Map.of(
                "password", TEST_PASSWORD,
                "firstName", FIRST_NAME
        );

        given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Тест создания курьера без обязательного поля password.
     * Проверяет возврат ошибки 400 при отсутствии пароля.
     */
    @Test
    @DisplayName("Отсутствие обязательного поля password")
    public void testCreateCourierWithoutPassword() {
        String testLogin = createLogin("testLogin_");

        Map<String, String> courier = Map.of(
                "login", testLogin,
                "firstName", FIRST_NAME
        );

        given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)  // Ожидаем ошибку 400
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Тест создания курьера с пустым телом запроса.
     * Проверяет возврат ошибки 400 при полностью пустом запросе.
     */
    @Test
    @DisplayName("Пустое тело запроса")
    public void testCreateCourierFailsWithEmptyBody() {
        Map<String, String> courier = Map.of();

        given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Генерирует уникальный логин для тестов.
     * Добавляет текущее время в миллисекундах к префиксу для обеспечения уникальности.
     *
     * @param loginPrefix префикс для логина
     * @return уникальный логин
     */
    private String createLogin(String loginPrefix) {
        return loginPrefix + System.currentTimeMillis();
    }

}