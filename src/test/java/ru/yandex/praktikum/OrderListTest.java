package ru.yandex.praktikum;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Тестовый класс для проверки функциональности получения списка заказов.
 * Тестирует API эндпоинт /api/v1/orders с различными параметрами запроса.
 *
 * <p>Класс содержит тесты для проверки:
 * <ul>
 *   <li>Получения списка заказов с различными параметрами фильтрации</li>
 *   <li>Проверки структуры ответа и наличия обязательных полей</li>
 *   <li>Работы пагинации и лимитирования результатов</li>
 *   <li>Обработки ошибок при некорректных параметрах</li>
 * </ul>
 *
 * <p>Тесты проверяют как успешные сценарии (статус код 200),
 * так и обработку ошибок (статус код 404).
 */
public class OrderListTest {

    /** Базовый URI API сервиса для тестирования */
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    /**
     * Настройка тестового окружения перед каждым тестом.
     * Устанавливает базовый URI для всех REST запросов.
     */
    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URI;
    }

    /**
     * Выполняет GET запрос на получение списка заказов с указанными параметрами.
     *
     * @param courierId ID курьера для фильтра (может быть null)
     * @param limit     максимальное количество заказов для получения (может быть null)
     * @param page      номер страницы (для пагинации, может быть null)
     * @return объект Response с результатом выполнения запроса
     */
    @Step("Получение списка заказов")
    private Response getOrders(Integer courierId, Integer limit, Integer page) {
        RequestSpecification requestSpec = given()
                .header("Content-type", "application/json");

        if (courierId != null) {
            requestSpec = requestSpec.queryParam("courierId", courierId);
        }

        if (limit != null) {
            requestSpec = requestSpec.queryParam("limit", limit);
        }

        if (page != null) {
            requestSpec = requestSpec.queryParam("page", page);
        }

        return requestSpec.when().get("/api/v1/orders");
    }

    /**
     * Проверяет успешное получение списка заказов без указания параметров.
     * Ожидает статус 200 и непустой список заказов с объектом pageInfo.
     */
    @Test
    @DisplayName("Получение списка заказов без параметров")
    public void testGetOrdersWithoutParams() {
        getOrders(null, null, null)
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class))
                .body("pageInfo", notNullValue());
    }

    /**
     * Проверяет работу параметра limit.
     * Ожидает, что в ответе ограничено число заказов в pageInfo.limit.
     */
    @Test
    @DisplayName("Получение списка заказов с лимитом")
    public void testGetOrdersWithLimit() {
        getOrders(null, 5, null)
                .then()
                .statusCode(200)
                .body("pageInfo.limit", equalTo(5));
    }

    /**
     * Проверяет пагинацию с параметрами page и limit.
     * Ожидает, что page и limit в response совпадают с запросом.
     */
    @Test
    @DisplayName("Получение списка заказов с пагинацией")
    public void testGetOrdersWithPagination() {
        getOrders(null, 10, 0)
                .then()
                .statusCode(200)
                .body("pageInfo.page", equalTo(0))
                .body("pageInfo.limit", equalTo(10));
    }

    /**
     * Проверяет ответ сервера при запросе заказов с несуществующим курьером.
     * Ожидается статус 404 и соответствующее сообщение об ошибке.
     */
    @Test
    @DisplayName("Получение списка заказов с несуществующим курьером")
    public void testGetOrdersWithNonExistentCourier() {
        getOrders(999999, null, null)
                .then()
                .statusCode(404)
                .body("message", containsString("Курьер с идентификатором"));
    }

    /** Проверяет наличие обязательных полей в каждом заказе. */
    @Test
    @DisplayName("Проверка структуры заказа в списке")
    public void testOrderStructureInList() {
        getOrders(null, 1, 0)
                .then()
                .statusCode(200)
                .body("orders[0].id", notNullValue())
                .body("orders[0].firstName", notNullValue())
                .body("orders[0].lastName", notNullValue())
                .body("orders[0].track", notNullValue());
    }

    /** Проверяет наличие полей пагинации в мета-информации ответа. */
    @Test
    @DisplayName("Проверка структуры pageInfo")
    public void testPageInfoStructure() {
        getOrders(null, 10, 0)
                .then()
                .statusCode(200)
                .body("pageInfo.page", notNullValue())
                .body("pageInfo.total", notNullValue())
                .body("pageInfo.limit", notNullValue());
    }

    /** Проверяет наличие информации о доступных станциях. */
    @Test
    @DisplayName("Проверка структуры availableStations")
    public void testAvailableStationsStructure() {
        getOrders(null, null, null)
                .then()
                .statusCode(200)
                .body("availableStations", notNullValue())
                .body("availableStations[0].name", notNullValue())
                .body("availableStations[0].number", notNullValue());
    }

    /** Проверяет наличие всех полей, которые должны возвращаться API. */
    @Test
    @DisplayName("Проверка полной структуры заказа в списке")
    public void testFullOrderStructureInList() {
        getOrders(null, 1, 0)
                .then()
                .statusCode(200)
                .body("orders[0].id", notNullValue())
                .body("orders[0].firstName", notNullValue())
                .body("orders[0].lastName", notNullValue())
                .body("orders[0].address", notNullValue())
                .body("orders[0].metroStation", notNullValue())
                .body("orders[0].phone", notNullValue())
                .body("orders[0].rentTime", notNullValue())
                .body("orders[0].deliveryDate", notNullValue())
                .body("orders[0].track", notNullValue())
                .body("orders[0].comment", notNullValue())
                .body("orders[0].createdAt", notNullValue())
                .body("orders[0].updatedAt", notNullValue())
                .body("orders[0].status", notNullValue());
    }

    /** Проверяет наличие всех полей информации о станциях. */
    @Test
    @DisplayName("Проверка полной структуры availableStations")
    public void testFullAvailableStationsStructure() {
        getOrders(null, null, null)
                .then()
                .statusCode(200)
                .body("availableStations", notNullValue())
                .body("availableStations[0].name", notNullValue())
                .body("availableStations[0].number", notNullValue())
                .body("availableStations[0].color", notNullValue());
    }

}