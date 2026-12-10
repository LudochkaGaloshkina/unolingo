package com.valek.controller.AuthControllers;

import com.valek.controller.DashboardController;
import com.valek.model.User;
import com.valek.service.AuthService;
import com.valek.view.navigation.FxmlViews;
import com.valek.view.navigation.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;
    private final ViewNavigator viewNavigator;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMeCheckBox;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {

        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Заполните все поля.");
            return;
        }

        try {
            User user = authService.login(email, password);

            if (user == null) {
                messageLabel.setText("Неверный логин или пароль.");
                return;
            }

            viewNavigator.open(
                    FxmlViews.DASHBOARD,
                    emailField,
                    (DashboardController controller) -> controller.setUser(user)
            );

        } catch (DataAccessException e) {
            messageLabel.setStyle("-fx-text-fill: #d64545;");
            messageLabel.setText("Не удалось выполнить вход. Проверьте подключение к БД.");
            e.printStackTrace();

        } catch (IllegalStateException e) {
            messageLabel.setText("Не удалось открыть главный экран.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenRegister() {
        viewNavigator.open(FxmlViews.REGISTER, emailField);
    }

    @FXML
    private void handleForgotPassword() {
        viewNavigator.open(FxmlViews.FORGOT_PASSWORD, emailField);
    }

    @FXML
    private void handleGuest() {
        messageLabel.setText(
                "Гостевой режим пока не реализован."
        );
    }
}
