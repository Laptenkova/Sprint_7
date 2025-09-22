package ru.yandex.praktikum.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.yandex.praktikum.api.CourierApi;
import ru.yandex.praktikum.models.Courier;

import java.util.Arrays;
import java.util.Collection;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;
import static ru.yandex.praktikum.api.CourierApi.*;

/**
 * Тестовый класс для проверки функциональности создания курьеров
 * Проверяет различные сценарии создания курьера через API
 */
@DisplayName("Тесты создания курьера")
@RunWith(Parameterized.class)
public class CourierCreationTest {

    /**
     * Имя курьера для тестов
     */
    private static final String FIRST_NAME = "Иван";

    /**
     * Пароль для тестовых курьеров
     */
    private static final String TEST_PASSWORD = "11111";

    /**
     * Сообщение об ошибке при недостаточных данных
     */
    private static final String INSUFFICIENT_DATA_MSG = "Недостаточно данных для создания учетной записи";

    /**
     * Сообщение об ошибке при дубликате логина
     */
    private static final String DUPLICATE_LOGIN_MSG = "Этот логин уже используется. Попробуйте другой.";

    /**
     * Логин текущего тестового курьера
     */
    private String currentTestLogin;

    /**
     * ID текущего тестового курьера для последующего удаления
     */
    private String currentTestCourierId;

    private final Courier courier;
    private final String testName;

    public CourierCreationTest(String testName, Courier courier) {
        this.testName = testName;
        this.courier = courier;
    }

    /**
     * Очистка тестовых данных после каждого теста.
     * Удаляет созданного курьера, если он был создан в тесте.
     */
    @After
    public void tearDown() {
        if (currentTestLogin != null && currentTestCourierId == null) {
            currentTestCourierId = CourierApi.getCourierId(currentTestLogin, TEST_PASSWORD);
        }
        if (currentTestCourierId != null) {
            CourierApi.deleteCourier(currentTestCourierId);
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

        Response response = CourierApi.createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME);
        currentTestCourierId = CourierApi.getCourierId(currentTestLogin, TEST_PASSWORD);

        assertEquals(SC_CREATED, response.statusCode());
        assertNotNull(response.path("ok"));
        assertTrue(response.path("ok"));
        assertNotNull("ID курьера должен быть не null", currentTestCourierId);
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

        // Создаем первого курьера
        Response response_first = CourierApi.createCourier(currentTestLogin, TEST_PASSWORD, FIRST_NAME);
        // Пытаемся создать второго курьера с тем же логином
        Response response_second = CourierApi.createCourier(currentTestLogin, "different_pass", "Илья");

        currentTestCourierId = CourierApi.getCourierId(currentTestLogin, TEST_PASSWORD);

        assertEquals(SC_CREATED, response_first.statusCode());

        assertEquals(SC_CONFLICT, response_second.statusCode());
        assertNotNull(response_second.path("message"));
        assertEquals(DUPLICATE_LOGIN_MSG, response_second.path("message"));

        assertNotNull("ID курьера должен быть не null", currentTestCourierId);
    }

    /**
     * Тест создания курьера без обязательного поля login.
     * Проверяет возврат ошибки 400 при отсутствии логина.
     */
    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {"Отсутствие логина", new Courier(null, TEST_PASSWORD, FIRST_NAME)},
                {"Отсутствие пароля", new Courier(createLogin("testLogin_"), null, FIRST_NAME)},
                {"Пустое тело запроса", new Courier(null, null, null)}
        });
    }

    @Test
    public void testCreateCourierWithMissingFields() {
        Response response = sendCustomCreateRequest(courier);

        assertEquals(SC_BAD_REQUEST, response.statusCode());
        assertNotNull("Response should have message field", response.path("message"));
        assertEquals(INSUFFICIENT_DATA_MSG, response.path("message"));
    }

    /**
     * Отправляет кастомный запрос на создание курьера
     *
     * @param courier данные курьера
     * @return Response от сервера
     */
    private Response sendCustomCreateRequest(Courier courier) {
        return io.restassured.RestAssured.given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(COURIER_URI);
    }
}