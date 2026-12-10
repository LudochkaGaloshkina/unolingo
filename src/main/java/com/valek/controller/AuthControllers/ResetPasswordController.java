
package com.valek.controller.AuthControllers;

import com.valek.service.mail.PasswordResetService;
import com.valek.view.navigation.FxmlViews;
import com.valek.view.navigation.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ResetPasswordController {

    private final PasswordResetService passwordResetService;
    private final ViewNavigator viewNavigator;

    @FXML
    private TextField codeField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private String email;

    public void setEmail(String email) {
        this.email = email;
    }

    @FXML
    private void handleResetPassword() {

        String code = codeField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (code.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {
            messageLabel.setText("Заполните все поля.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Пароли не совпадают.");
            return;
        }

        try {
            passwordResetService.resetPassword(
                    email,
                    code,
                    password
            );

            messageLabel.setStyle("-fx-text-fill: #218838;");
            messageLabel.setText("Пароль успешно изменён!");

        } catch (IllegalArgumentException e) {
            messageLabel.setStyle("-fx-text-fill: #d64545;");
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleBackToLogin() {
        viewNavigator.open(FxmlViews.LOGIN, codeField);
    }
}
