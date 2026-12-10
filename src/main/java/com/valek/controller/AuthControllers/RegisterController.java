
package com.valek.controller.AuthControllers;

import com.valek.domain.EnglishLevel;
import com.valek.service.AuthService;
import com.valek.service.security.PasswordPolicy;
import com.valek.view.navigation.FxmlViews;
import com.valek.view.navigation.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class RegisterController {

    private final AuthService authService;
    private final ViewNavigator viewNavigator;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private ComboBox<String> levelComboBox;

    @FXML
    private CheckBox termsCheckBox;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        levelComboBox.getItems().addAll(
                EnglishLevel.names()
        );

        levelComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleRegister() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String level = levelComboBox.getValue();

        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Заполните все поля.");
            return;
        }

        try {
            PasswordPolicy.requireValid(password);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Пароли не совпадают.");
            return;
        }

        if (level == null) {
            showError("Выберите уровень английского.");
            return;
        }

        if (!termsCheckBox.isSelected()) {
            showError("Необходимо принять условия использования.");
            return;
        }

        try {
            authService.register(username, email, password, level);

            messageLabel.setStyle("-fx-text-fill: #218838;");
            messageLabel.setText("Регистрация успешна! Теперь войдите.");

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (DataAccessException e) {
            showError("Не удалось зарегистрироваться. Проверьте подключение к БД.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenLogin() {
        viewNavigator.open(FxmlViews.LOGIN, usernameField);
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: #d64545;");
        messageLabel.setText(message);
    }
}
