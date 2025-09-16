package ru.yandex.praktikum;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.notNullValue;

/**
 * Параметризованный тестовый класс для проверки создания заказов с различными цветами.
 * Тестирует API эндпоинт создания заказа (/api/v1/orders) с различными комбинациями цветов.
 *
 * <p>Класс использует JUnit Parameterized runner для запуска тестов с разными наборами данных.
 * Проверяет четыре различных сценария:
 * <ul>
 *   <li>Создание заказа с BLACK цветом</li>
 *   <li>Создание заказа с GREY цветом</li>
 *   <li>Создание заказа с обоими цветами (BLACK и GREY)</li>
 *   <li>Создание заказа без указания цвета</li>
 * </ul>
 *
 * <p>Для каждого теста проверяется:
 * <ul>
 *   <li>Статус код ответа (201 - Created)</li>
 *   <li>Наличие не-null значения track number в ответе</li>
 *   <li>Тип данных track number (должен быть числом)</li>
 * </ul>
 */
@RunWith(Parameterized.class)
public class OrderCreationTest {

    /** Базовый URI API сервиса для тестирования */
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    /**
     * Список цветов для создания заказа в конкретном тестовом запуске.
     * Может содержать: "BLACK", "GREY", оба цвета или null
     */
    private final List<String> colors;

    /** Название теста, которое будет отображаться в отчетах и консоли. */
    private final String testName;

    /**
     * Конструктор параметризованного теста.
     *
     * @param testName Название теста для отображения
     * @param colors   Список цветов для заказа (может быть null)
     */
    public OrderCreationTest(String testName, List<String> colors) {
        this.testName = testName;
        this.colors = colors;
    }

    /**
     * Настройка тестового окружения перед каждым тестом.
     * Устанавливает базовый URI для всех REST запросов.
     */
    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URI;
    }

    /**
     * Набор данных для параметризованного запуска теста.
     * Каждый массив содержит описание и список цветов.
     *
     * @return коллекция параметров для каждого запуска теста
     */
    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {"Создание заказа с BLACK цветом", List.of("BLACK")},
                {"Создание заказа с GREY цветом", List.of("GREY")},
                {"Создание заказа с обоими цветами", List.of("BLACK", "GREY")},
                {"Создание заказа без указания цвета", null}
        });
    }

    /**
     * Метод создает заказ с заданными цветами.
     * Если цвета переданы, они добавляются в тело запроса.
     *
     * @param colors Список цветов для заказа (или null)
     * @return Response от сервера после создания заказа
     */
    @Step("Создание заказа")
    private Response createOrder(List<String> colors) {
        Map<String, Object> order = Map.of(
                "firstName", "Иван",
                "lastName", "Иванов",
                "address", "Большая Черкизовская улица, 26",
                "metroStation", 2,
                "phone", "+7 951 234 56 78",
                "rentTime", 5,
                "deliveryDate", "2025-09-18",
                "comment", "Привезти после 17-00"
        );

        if (colors != null) {
            order = Map.of(
                    "firstName", "Иван",
                    "lastName", "Иванов",
                    "address", "Большая Черкизовская улица, 26",
                    "metroStation", 2,
                    "phone", "+7 951 234 56 78",
                    "rentTime", 5,
                    "deliveryDate", "2025-09-18",
                    "comment", "Привезти после 17-00",
                    "color", colors
            );
        }

        return given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/api/v1/orders");
    }

    /**
     * Проверяет успешное создание заказа с различными комбинациями цветов.
     * Проверяет, что API возвращает корректный статус код и track number.
     *
     * <p>Тест выполняется для каждого набора параметров из метода data().
     */
    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void testOrderCreationWithDifferentColors() {
        createOrder(colors)
                .then()
                .statusCode(201)
                .body("track", notNullValue())
                .body("track", instanceOf(Number.class));
    }

}
