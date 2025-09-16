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
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;

/**
 * Тестовый класс для проверки функциональности авторизации курьеров.
 * Содержит тесты для REST API endpoint /api/v1/courier/login
 * Проверяет различные сценарии входа в систему: успешная авторизация,
 * ошибки при неверных данных, отсутствии обязательных полей.
 */
public class CourierLoginTest {

    /** Имя курьера для тестовых данных */
    private static final String FIRST_NAME = "Иван";

    /** Базовый URI тестового окружения */
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    /** Сообщение об ошибке при недостаточных данных для входа */
    private static final String INSUFFICIENT_DATA_MSG = "Недостаточно данных для входа";

    /** Сообщение об ошибке при ненайденной учетной записи */
    private static final String ACCOUNT_NOT_FOUND_MSG = "Учетная запись не найдена";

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
     * Включает обработку ошибок при получении ID курьера.
     */
    @After
    public void tearDown() {
        if (currentTestLogin != null && currentTestCourierId == null) {
            try {
                currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
            } catch (Exception e) {
                System.out.println("Не удалось получить ID для удаления: " + e.getMessage());
                return;
            }
        }
        if (currentTestCourierId != null) {
            deleteCourier(currentTestCourierId);
        }

        currentTestLogin = null;
        currentTestCourierId = null;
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
     * Выполняет авторизацию курьера в системе.
     *
     * @param login логин курьера
     * @param password пароль курьера
     * @return Response объект с ответом сервера, содержащий ID курьера
     */
    @Step("Логин курьера")
    private Response loginCourier(String login, String password) {
        Map<String, String> credentials = Map.of(
                "login", login,
                "password", password
        );

        return given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/api/v1/courier/login");
    }

    /**
     * Получает ID курьера по его логину и паролю.
     *
     * @param login    логин курьера
     * @param password пароль курьера
     * @return ID курьера в системе
     */
    @Step("Получение ID курьера через логин")
    private String getCourierId(String login, String password) {
        Response response = loginCourier(login, password)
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
     * Генерирует уникальный логин для тестов.
     * Добавляет текущее время в миллисекундах к префиксу для обеспечения уникальности.
     *
     * @param prefix префикс для логина
     * @return уникальный логин
     */
    @Step("Создание уникального логина")
    private String createLogin(String prefix) {
        return prefix + System.currentTimeMillis();
    }

    /**
     * Тест успешной авторизации курьера.
     * Проверяет что курьер может войти в систему и получает ID.
     */
    @Test
    @DisplayName("Курьер может авторизоваться")
    public void testCourierCanLogin() {
        currentTestLogin = createLogin("LoginTest_");

        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);

        loginCourier(currentTestLogin, TEST_PASSWORD)
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("id", not(emptyString()));

        currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест проверки формата возвращаемого ID при авторизации.
     * Проверяет что ID является непустой строкой, содержащей только цифры.
     */
    @Test
    @DisplayName("Успешный запрос возвращает id")
    public void testSuccessfulLoginReturnsId() {
        currentTestLogin = createLogin("IdTest_");
        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);

        Response loginResponse = loginCourier(currentTestLogin, TEST_PASSWORD)
                .then()
                .statusCode(200)
                .extract().response();

        String courierId = loginResponse.jsonPath().getString("id");

        assertNotNull("ID не должен быть null", courierId);
        assertFalse("ID не должен быть пустым", courierId.isEmpty());
        assertTrue("ID должен содержать только цифры", courierId.matches("\\d+"));

        currentTestCourierId = courierId;
    }

    /**
     * Тест авторизации с неверным паролем.
     * Проверяет что система возвращает ошибку 404 при неверном пароле.
     */
    @Test
    @DisplayName("Ошибка при неправильном пароле")
    public void testLoginWithWrongPassword() {
        currentTestLogin = createLogin("WrongPass_");
        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);

        loginCourier(currentTestLogin, "wrong_password")
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MSG));

        currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест авторизации с неверным логином.
     * Проверяет что система возвращает ошибку 404 при неверном логине.
     */
    @Test
    @DisplayName("Ошибка при неправильном логине")
    public void testLoginWithWrongLogin() {
        currentTestLogin = createLogin("WrongLogin_");
        createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);

        loginCourier("nonexistent_login", TEST_PASSWORD)
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MSG));

        currentTestCourierId = getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест авторизации без указания логина.
     * Проверяет что система возвращает ошибку 400 при отсутствии логина.
     */
    @Test
    @DisplayName("Ошибка при отсутствии логина")
    public void testLoginWithoutLogin() {
        Map<String, String> credentials = Map.of(
                "password", TEST_PASSWORD
        );

        given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400) // ✅ Ожидаем 400 Bad Request
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Тест авторизации без указания пароля.
     * Проверяет что система возвращает ошибку 400 при отсутствии пароля.
     */
    @Test
    @DisplayName("Ошибка при отсутствии пароля")
    public void testLoginWithoutPassword() {
        String testLogin = createLogin("NoPassword_");

        Map<String, String> credentials = Map.of(
                "login", testLogin
        );

        given()
                .log().all()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Тест авторизации с пустым телом запроса.
     * Проверяет что система возвращает ошибку 400 при полностью пустом запросе.
     */
    @Test
    @DisplayName("Ошибка при пустом теле запроса")
    public void testLoginWithEmptyBody() {
        Map<String, String> credentials = Map.of();

        given()
                .log().all()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo(INSUFFICIENT_DATA_MSG));
    }

    /**
     * Тест авторизации несуществующего пользователя.
     * Проверяет что система возвращает ошибку 404 для несуществующего курьера.
     */
    @Test
    @DisplayName("Ошибка при несуществующем пользователе")
    public void testLoginWithNonExistentUser() {
        loginCourier("nonexistent_user_12345", "any_password")
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MSG));
    }

}





