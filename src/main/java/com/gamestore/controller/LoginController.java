package com.gamestore.controller;

import com.gamestore.exception.AuthException;
import com.gamestore.model.SystemUser;
import com.gamestore.model.UserRole;
import com.gamestore.service.AuthService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     passwordTextField;
    @FXML private Label         statusLabel;
    @FXML private javafx.scene.control.Button showPasswordButton;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        statusLabel.setText("Ready.");
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
    }

    @FXML
    private void handleLogin() {
        try {
            SystemUser user = authService.login(emailField.getText(), passwordField.getText());
            if (user.getRole() == UserRole.CUSTOMER) {
                SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
            } else {
                SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
            }
        } catch (AuthException e) {
            statusLabel.setText(e.getMessage());
            AlertHelper.showError("Login Failed", e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.REGISTER);
    }

    @FXML
    private void handleForgotPassword() {
        SceneManager.getInstance().openDialog(SceneManager.Screen.FORGOT_PASSWORD_DIALOG, "Recover Password", null);
    }

    @FXML
    private void handleTogglePassword() {
        boolean visible = passwordTextField.isVisible();
        passwordTextField.setVisible(!visible);
        passwordTextField.setManaged(!visible);
        passwordField.setVisible(visible);
        passwordField.setManaged(visible);
        showPasswordButton.setText(visible ? "👁" : "🔒");
    }

    @FXML
    private void handleToggleTheme() {
        ThemeManager.getInstance().toggleTheme();
    }
}
