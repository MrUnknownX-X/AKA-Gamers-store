package com.gamestore.controller;

import com.gamestore.exception.AuthException;
import com.gamestore.service.AuthService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;

public class ResetPasswordController {

    @FXML private Label emailLabel;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;
    @FXML private PasswordField confirmField;
    @FXML private TextField confirmTextField;
    @FXML private Button showPasswordButton;
    @FXML private Label errorLabel;

    private String userEmail;
    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        confirmTextField.textProperty().bindBidirectional(confirmField.textProperty());
    }

    public void initData(String email) {
        this.userEmail = email;
        emailLabel.setText("Resetting password for: " + email);
    }

    @FXML
    private void handleResetPassword() {
        String password = passwordField.getText();
        String confirm = confirmField.getText();

        if (password.isEmpty()) {
            showError("Password cannot be empty.");
            return;
        }

        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        try {
            authService.resetPassword(userEmail, password);
            AlertHelper.showInfo("Success", "Your password has been reset successfully. Please log in with your new password.");
            SceneManager.getInstance().switchTo(SceneManager.Screen.LOGIN);
        } catch (AuthException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.LOGIN);
    }

    @FXML
    private void handleTogglePassword() {
        boolean visible = passwordTextField.isVisible();
        passwordTextField.setVisible(!visible);
        passwordTextField.setManaged(!visible);
        passwordField.setVisible(visible);
        passwordField.setManaged(visible);
        
        confirmTextField.setVisible(!visible);
        confirmTextField.setManaged(!visible);
        confirmField.setVisible(visible);
        confirmField.setManaged(visible);
        
        showPasswordButton.setText(visible ? "👁" : "🔒");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
