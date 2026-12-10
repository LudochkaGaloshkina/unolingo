package com.valek.view.navigation;

/**
 * Пути к FXML-экранам приложения в одном месте,
 * чтобы не дублировать строковые литералы по контроллерам.
 */
public final class FxmlViews {

    public static final String LOGIN = "/fxml/AuthPages/login.fxml";
    public static final String REGISTER = "/fxml/AuthPages/register.fxml";
    public static final String FORGOT_PASSWORD = "/fxml/AuthPages/forgot-password.fxml";
    public static final String RESET_PASSWORD = "/fxml/AuthPages/reset-password.fxml";
    public static final String DASHBOARD = "/fxml/dashboard.fxml";

    private FxmlViews() {
    }
}
