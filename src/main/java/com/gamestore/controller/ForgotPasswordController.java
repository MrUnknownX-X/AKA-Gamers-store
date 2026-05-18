package com.gamestore.controller;

import com.gamestore.dao.UserDao;
import com.gamestore.service.EmailService;
import com.gamestore.service.OTPService;
import com.gamestore.util.SceneManager;
import com.gamestore.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import com.gamestore.controller.OtpDialogController;

public class ForgotPasswordController {

    @FXML private TextField emailField;
    @FXML private Label errorLabel;

    private final UserDao userDao = new UserDao();
    private final OTPService otpService = OTPService.getInstance();
    private final EmailService emailService = EmailService.getInstance();

    @FXML
    private void handleSendOtp() {
        String email = emailField.getText().trim();

        if (!ValidationUtils.isValidEmail(email)) {
            showError("Please enter a valid email address.");
            return;
        }

        if (!userDao.emailExists(email.toLowerCase())) {
            showError("This email is not registered.");
            return;
        }

        // Send OTP
        String otp = otpService.generateOTP(email);
        emailService.sendOtp(email, otp);

        // Close this dialog and open OTP dialog
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();

        // Open OTP Dialog
        OtpDialogController otpController = SceneManager.getInstance().openDialog(
            SceneManager.Screen.OTP_DIALOG,
            "Verify Identity",
            c -> c.initData(email)
        );

        if (otpController != null && otpController.isVerified()) {
            // Transition to Reset Password screen
            ResetPasswordController resetController = SceneManager.getInstance().switchToWithController(SceneManager.Screen.RESET_PASSWORD);
            if (resetController != null) {
                resetController.initData(email);
            }
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
