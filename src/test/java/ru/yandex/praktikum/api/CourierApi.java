package ru.yandex.praktikum.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.praktikum.models.CourierCredentials;
import ru.yandex.praktikum.models.Courier;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Класс для работы с API курьеров
 * Содержит методы для создания, авторизации и удаления курьеров
 */
public class CourierApi {

    public static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";
    public static final String COURIER_URI = "/api/v1/courier";

    /**
     * Создаёт курьера с указанными данными
     *
     * @param login     логин курьера
     * @param password  пароль курьера
     * @param firstName имя курьера
     * @return Response от сервера
     */
    @Step("Создание курьера")
    public static Response createCourier(String login, String password, String firstName) {
        Courier courier = new Courier(login, password, firstName);

        return given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(COURIER_URI);
    }

    /**
     * Авторизует курьера и получает его ID
     *
     * @param login    логин курьера
     * @param password пароль курьера
     * @return Response от сервера
     */
    @Step("Авторизация курьера")
    public static Response loginCourier(String login, String password) {
        CourierCredentials credentials = new CourierCredentials(login, password);

        return given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post(COURIER_URI + "/login");
    }

    /**
     * Получает ID курьера после успешной авторизации
     *
     * @param login    логин курьера
     * @param password пароль курьера
     * @return ID курьера в системе как строка
     */
    @Step("Получение ID курьера")
    public static String getCourierId(String login, String password) {
        Response response = loginCourier(login, password);
        if (response.getStatusCode() != SC_OK) {
            return null;
        }
        return response.jsonPath().getString("id");
    }

    /**
     * Удаляет курьера по его ID
     *
     * @param id идентификатор курьера для удаления
     * @return Response от сервера
     */
    @Step("Удаление курьера по ID: {id}")
    public static Response deleteCourier(String id) {
        return given()
                .baseUri(BASE_URI)
                .header("Content-type", "application/json")
                .when()
                .delete(COURIER_URI + "/" + id);
    }

    /**
     * Генерирует уникальный логин для тестов.
     * Добавляет текущее время в миллисекундах к префиксу для обеспечения уникальности.
     *
     * @param loginPrefix префикс для логина
     * @return уникальный логин
     */
    public static String createLogin(String loginPrefix) {
        return loginPrefix + System.currentTimeMillis();
    }

}
