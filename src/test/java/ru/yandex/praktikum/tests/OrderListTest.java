package ru.yandex.praktikum.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import ru.yandex.praktikum.api.OrderApi;

import java.util.List;

import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.Assert.*;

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

    /**
     * Проверяет успешное получение списка заказов без указания параметров.
     * Ожидает статус 200 и непустой список заказов с объектом pageInfo.
     */
    @Test
    @DisplayName("Получение списка заказов без параметров")
    public void testGetOrdersWithoutParams() {
        Response response = OrderApi.getOrders(null, null, null);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("orders"));
        assertTrue(response.path("orders") instanceof List);
        assertNotNull(response.path("pageInfo"));
    }

    /**
     * Проверяет работу параметра limit.
     * Ожидает, что в ответе ограничено число заказов в pageInfo.limit.
     */
    @Test
    @DisplayName("Получение списка заказов с лимитом")
    public void testGetOrdersWithLimit() {
        Response response = OrderApi.getOrders(null, 5, null);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("pageInfo.limit"));
        assertEquals(5, (int) response.path("pageInfo.limit"));
    }

    /**
     * Проверяет пагинацию с параметрами page и limit.
     * Ожидает, что page и limit в response совпадают с запросом.
     */
    @Test
    @DisplayName("Получение списка заказов с пагинацией")
    public void testGetOrdersWithPagination() {
        Response response = OrderApi.getOrders(null, 10, 0);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("pageInfo.page"));
        assertEquals(0, (int) response.path("pageInfo.page"));
        assertNotNull(response.path("pageInfo.limit"));
        assertEquals(10, (int) response.path("pageInfo.limit"));
    }

    /**
     * Проверяет ответ сервера при запросе заказов с несуществующим курьером.
     * Ожидается статус 404 и соответствующее сообщение об ошибке.
     */
    @Test
    @DisplayName("Получение списка заказов с несуществующим курьером")
    public void testGetOrdersWithNonExistentCourier() {
        Response response = OrderApi.getOrders(999999, null, null);

        assertEquals(SC_NOT_FOUND, response.statusCode());
        assertNotNull(response.path("message"));
        assertTrue(response.path("message").toString().contains("Курьер с идентификатором"));
    }

    /**
     * Проверяет наличие обязательных полей в каждом заказе.
     */
    @Test
    @DisplayName("Проверка структуры заказа в списке")
    public void testOrderStructureInList() {
        Response response = OrderApi.getOrders(null, 1, 0);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("orders[0].id"));
        assertNotNull(response.path("orders[0].firstName"));
        assertNotNull(response.path("orders[0].lastName"));
        assertNotNull(response.path("orders[0].track"));
    }

    /**
     * Проверяет наличие полей пагинации в мета-информации ответа.
     */
    @Test
    @DisplayName("Проверка структуры pageInfo")
    public void testPageInfoStructure() {
        Response response = OrderApi.getOrders(null, 10, 0);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("pageInfo.page"));
        assertNotNull(response.path("pageInfo.total"));
        assertNotNull(response.path("pageInfo.limit"));
    }

    /**
     * Проверяет наличие информации о доступных станциях.
     */
    @Test
    @DisplayName("Проверка структуры availableStations")
    public void testAvailableStationsStructure() {
        Response response = OrderApi.getOrders(null, null, null);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("availableStations"));
        assertNotNull(response.path("availableStations[0].name"));
        assertNotNull(response.path("availableStations[0].number"));
    }

    /**
     * Проверяет наличие всех полей, которые должны возвращаться API.
     */
    @Test
    @DisplayName("Проверка полной структуры заказа в списке")
    public void testFullOrderStructureInList() {
        Response response = OrderApi.getOrders(null, 1, 0);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("orders[0].id"));
        assertNotNull(response.path("orders[0].firstName"));
        assertNotNull(response.path("orders[0].lastName"));
        assertNotNull(response.path("orders[0].address"));
        assertNotNull(response.path("orders[0].metroStation"));
        assertNotNull(response.path("orders[0].phone"));
        assertNotNull(response.path("orders[0].rentTime"));
        assertNotNull(response.path("orders[0].deliveryDate"));
        assertNotNull(response.path("orders[0].track"));
        assertNotNull(response.path("orders[0].comment"));
        assertNotNull(response.path("orders[0].createdAt"));
        assertNotNull(response.path("orders[0].updatedAt"));
        assertNotNull(response.path("orders[0].status"));
    }

    /**
     * Проверяет наличие всех полей информации о станциях.
     */
    @Test
    @DisplayName("Проверка полной структуры availableStations")
    public void testFullAvailableStationsStructure() {
        Response response = OrderApi.getOrders(null, null, null);

        assertEquals(SC_OK, response.statusCode());
        assertNotNull(response.path("availableStations"));
        assertNotNull(response.path("availableStations[0].name"));
        assertNotNull(response.path("availableStations[0].number"));
        assertNotNull(response.path("availableStations[0].color"));
    }

}
