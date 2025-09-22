package ru.yandex.praktikum.models;

/**
 * Модель данных курьера с основными полями: логин, пароль и имя.
 * Используется для передачи данных в API и тестах.
 */
public final class Courier {

    /**
     * Логин курьера для авторизации в системе
     */
    private final String login;

    /**
     * Пароль курьера для авторизации в системе
     */
    private final String password;

    /**
     * Имя курьера для отображения в системе
     */
    private final String firstName;

    /**
     * Конструктор для создания объекта курьера.
     *
     * @param login     логин курьера
     * @param password  пароль курьера
     * @param firstName имя курьера
     */
    public Courier(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }

    /**
     * Возвращает логин курьера.
     *
     * @return логин курьера в виде строки
     */
    public String getLogin() {
        return login;
    }

    /**
     * Возвращает пароль курьера.
     *
     * @return пароль курьера в виде строки
     */
    public String getPassword() {
        return password;
    }

    /**
     * Возвращает имя курьера.
     *
     * @return имя курьера в виде строки
     */
    public String getFirstName() {
        return firstName;
    }

}
