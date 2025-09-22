package ru.yandex.praktikum.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.yandex.praktikum.api.OrderApi;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.junit.Assert.*;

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

    /**
     * Список цветов для создания заказа в конкретном тестовом запуске.
     * Может содержать: "BLACK", "GREY", оба цвета или null
     */
    private final List<String> colors;

    /**
     * Название теста, которое будет отображаться в отчетах и консоли.
     */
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
     * Проверяет успешное создание заказа с различными комбинациями цветов.
     * Проверяет, что API возвращает корректный статус код и track number.
     *
     * <p>Тест выполняется для каждого набора параметров из метода data().
     */
    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void testOrderCreationWithDifferentColors() {
        Response response = OrderApi.createOrder(colors);

        assertEquals(SC_CREATED, response.statusCode());
        assertNotNull(response.path("track"));
        assertTrue(response.path("track") instanceof Number);
    }

}
