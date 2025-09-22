package ru.yandex.praktikum.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Класс для работы с API заказов
 * Содержит методы для создания заказов и получения списка заказов
 */
public class OrderApi {

    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    /**
     * Создаёт заказ с указанными параметрами
     *
     * @param colors список цветов (может быть null)
     * @return Response от сервера
     */
    @Step("Создание заказа")
    public static Response createOrder(List<String> colors) {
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
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/api/v1/orders");
    }

    /**
     * Получает список заказов с опциональными параметрами
     *
     * @param courierId идентификатор курьера (может быть null)
     * @param limit     лимит заказов (может быть null)
     * @param page      номер страницы (может быть null)
     * @return Response от сервера
     */
    @Step("Получение списка заказов")
    public static Response getOrders(Integer courierId, Integer limit, Integer page) {
        return given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .queryParam("courierId", courierId)
                .queryParam("limit", limit)
                .queryParam("page", page)
                .when()
                .get("/api/v1/orders");
    }

}
