package ru.yandex.praktikum.models;

/**
 * Модель данных для авторизации курьера
 * Содержит только логин и пароль, необходимые для входа в систему
 */
public final class CourierCredentials {
    private final String login;
    private final String password;

    /**
     * Конструктор для создания учетных данных курьера
     *
     * @param login    логин курьера
     * @param password пароль курьера
     */

    public CourierCredentials(String login, String password) {
        this.login = login;
        this.password = password;
    }

    /**
     * Конструктор только с логином (пароль = null)
     *
     * @param login логин курьера
     * @return объект только с логином
     */
    public static CourierCredentials withLogin(String login) {
        return new CourierCredentials(login, null);
    }

    /**
     * Конструктор только с паролем (логин = null)
     *
     * @param password пароль курьера
     * @return объект только с паролем
     */
    public static CourierCredentials withPassword(String password) {
        return new CourierCredentials(null, password);
    }

    /**
     * Конструктор для пустых учетных данных
     *
     * @return объект с null логином и паролем
     */
    public static CourierCredentials empty() {
        return new CourierCredentials(null, null);
    }

}
