package com.valek.controller.AuthControllers;

import com.valek.service.mail.PasswordResetService;
import com.valek.view.navigation.FxmlViews;
import com.valek.view.navigation.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final PasswordResetService passwordResetService;
    private final ViewNavigator viewNavigator;

    @FXML
    private TextField emailField;

    @FXML
    private Label messageLabel;


    @FXML
    private void handleSendCode() {

        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            messageLabel.setText("Введите электронную почту.");
            return;
        }

        try {
            passwordResetService.sendResetCode(email);
        } catch (Exception e) {
            messageLabel.setText("Не удалось отправить код. Попробуйте позже.");
            e.printStackTrace();
            return;
        }

        viewNavigator.open(
                FxmlViews.RESET_PASSWORD,
                emailField,
                (ResetPasswordController controller) -> controller.setEmail(email)
        );
    }


    @FXML
    private void handleBackToLogin() {
        viewNavigator.open(FxmlViews.LOGIN, emailField);
    }
}
