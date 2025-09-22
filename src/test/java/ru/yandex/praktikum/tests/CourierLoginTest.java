package ru.yandex.praktikum.tests;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.api.CourierApi;
import ru.yandex.praktikum.models.CourierCredentials;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;
import static ru.yandex.praktikum.api.CourierApi.BASE_URI;
import static ru.yandex.praktikum.api.CourierApi.COURIER_URI;


/**
 * Тестовый класс для проверки функциональности авторизации курьеров.
 * Содержит тесты для REST API endpoint /api/v1/courier/login
 * Проверяет различные сценарии входа в систему: успешная авторизация,
 * ошибки при неверных данных, отсутствии обязательных полей.
 */
@DisplayName("Тесты авторизации курьера")
public class CourierLoginTest {

    /**
     * Имя курьера для тестовых данных
     */
    private static final String FIRST_NAME = "Иван";

    /**
     * Сообщение об ошибке при недостаточных данных для входа
     */
    private static final String INSUFFICIENT_DATA_MSG = "Недостаточно данных для входа";

    /**
     * Сообщение об ошибке при ненайденной учетной записи
     */
    private static final String ACCOUNT_NOT_FOUND_MSG = "Учетная запись не найдена";

    /**
     * Пароль для тестовых курьеров
     */
    private static final String TEST_PASSWORD = "11111";

    /**
     * Логин текущего тестового курьера
     */
    private String currentTestLogin;

    /**
     * ID текущего тестового курьера для последующего удаления
     */
    private String currentTestCourierId;

    /**
     * Создание тестового курьера перед всеми тестами
     */
    @Before
    public void setUp() {
        currentTestLogin = createLogin("LoginTest_");

        // Создаем курьера один раз перед всеми тестами
        CourierApi.createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME);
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
                currentTestCourierId = CourierApi.getCourierId(currentTestLogin, TEST_PASSWORD);
            } catch (Exception e) {
                System.out.println("Курьер уже удален: " + e.getMessage());
                return;
            }
        }
        if (currentTestCourierId != null) {
            CourierApi.deleteCourier(currentTestCourierId);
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

        Response response = CourierApi.loginCourier(currentTestLogin, TEST_PASSWORD);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("id"));
        assertFalse(response.path("id").toString().isEmpty());

        currentTestCourierId = CourierApi.getCourierId(currentTestLogin, TEST_PASSWORD);
    }

    /**
     * Тест проверки формата возвращаемого ID при авторизации.
     * Проверяет что ID является непустой строкой, содержащей только цифры.
     */
    @Test
    @DisplayName("Успешный запрос возвращает id")
    public void testSuccessfulLoginReturnsId() {

        Response loginResponse = CourierApi.loginCourier(currentTestLogin, TEST_PASSWORD);
        String courierId = loginResponse.jsonPath().getString("id");

        assertNotNull("ID не должен быть null", courierId);
        assertFalse("ID не должен быть пустым", courierId.isEmpty());
        assertTrue("ID должен содержать только цифры", courierId.matches("\\d+"));
        assertEquals(SC_OK, loginResponse.statusCode());

        currentTestCourierId = courierId;
    }

    /**
     * Тест авторизации с неверным паролем.
     * Проверяет что система возвращает ошибку 404 при неверном пароле.
     */
    @Test
    @DisplayName("Ошибка при неправильном пароле")
    public void testLoginWithWrongPassword() {
        Response response = CourierApi.loginCourier(currentTestLogin, "wrong_password");

        obtainAsserts(response, SC_NOT_FOUND, ACCOUNT_NOT_FOUND_MSG);
    }

    /**
     * Тест авторизации с неверным логином.
     * Проверяет что система возвращает ошибку 404 при неверном логине.
     */
    @Test
    @DisplayName("Ошибка при неправильном логине")
    public void testLoginWithWrongLogin() {
        Response response = CourierApi.loginCourier("nonexistent_login", TEST_PASSWORD);

        obtainAsserts(response, SC_NOT_FOUND, ACCOUNT_NOT_FOUND_MSG);
    }

    /**
     * Тест авторизации без указания логина.
     * Проверяет что система возвращает ошибку 400 при отсутствии логина.
     */
    @Test
    @DisplayName("Ошибка при отсутствии логина")
    public void testLoginWithoutLogin() {
        CourierCredentials credentials = CourierCredentials.withPassword(TEST_PASSWORD);
        Response response = sendCustomLoginRequest(credentials);

        obtainAsserts(response, SC_BAD_REQUEST, INSUFFICIENT_DATA_MSG);
    }


    /**
     * Тест авторизации без указания пароля.
     * Проверяет что система возвращает ошибку 400 при отсутствии пароля.
     */
    @Test
    @DisplayName("Ошибка при отсутствии пароля")
    public void testLoginWithoutPassword() {
        String testLogin = createLogin("NoPassword_");
        CourierCredentials credentials = CourierCredentials.withLogin(testLogin);
        Response response = sendCustomLoginRequest(credentials);

        obtainAsserts(response, SC_BAD_REQUEST, INSUFFICIENT_DATA_MSG);
    }


    /**
     * Тест авторизации с пустым телом запроса.
     * Проверяет что система возвращает ошибку 400 при полностью пустом запросе.
     */
    @Test
    @DisplayName("Ошибка при пустом теле запроса")
    public void testLoginWithEmptyBody() {
        CourierCredentials credentials = CourierCredentials.empty();
        Response response = sendCustomLoginRequest(credentials);

        obtainAsserts(response, SC_BAD_REQUEST, INSUFFICIENT_DATA_MSG);
    }


    /**
     * Тест авторизации несуществующего пользователя.
     * Проверяет что система возвращает ошибку 404 для несуществующего курьера.
     */
    @Test
    @DisplayName("Ошибка при несуществующем пользователе")
    public void testLoginWithNonExistentUser() {
        Response response = CourierApi.loginCourier("nonexistent_user_12345", "any_password");

        obtainAsserts(response, SC_NOT_FOUND, ACCOUNT_NOT_FOUND_MSG);
    }

    /**
     * Выполняет базовые проверки ответа сервера.
     * Проверяет соответствие статус кода и сообщения ожидаемым значениям.
     *
     * @param response   ответ сервера для проверки
     * @param statusCode ожидаемый HTTP статус код
     * @param message    ожидаемое сообщение в теле ответа
     */
    private void obtainAsserts(Response response, int statusCode, String message) {
        assertEquals(statusCode, response.statusCode());
        assertNotNull(response.path("message"));
        assertEquals(message, response.path("message"));
    }

    /**
     * Отправляет кастомный запрос на авторизацию курьера
     * Используется для тестов с нестандартными телами запросов
     *
     * @param credentials данные для авторизации
     * @return Response от сервера
     */
    private Response sendCustomLoginRequest(CourierCredentials credentials) {
        return given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post(COURIER_URI + "/login");
    }
}
