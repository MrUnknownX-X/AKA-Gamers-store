package com.gamestore.controller;

import com.gamestore.exception.AuthException;
import com.gamestore.service.AuthService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.ValidationUtils;
import com.gamestore.service.OTPService;
import com.gamestore.service.EmailService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.gamestore.controller.OtpDialogController;

public class RegisterController {

    @FXML private TextField     nameField;
    @FXML private TextField     usernameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     passwordTextField;
    @FXML private TextField     addressField;
    @FXML private TextField     phoneField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField     confirmTextField;
    @FXML private javafx.scene.control.Label matchLabel;
    
    @FXML private javafx.scene.control.Button showPasswordButton;
    @FXML private javafx.scene.control.Button registerButton;
    
    @FXML private javafx.scene.layout.VBox passwordRulesBox;
    @FXML private javafx.scene.control.Label ruleLength;
    @FXML private javafx.scene.control.Label ruleUpper;
    @FXML private javafx.scene.control.Label ruleLower;
    @FXML private javafx.scene.control.Label ruleNumber;
    @FXML private javafx.scene.control.Label ruleSpecial;
    @FXML private javafx.scene.control.Label ruleNoSpace;

    private final AuthService authService = new AuthService();
    private boolean isPasswordValid = false;
    private boolean isPasswordMatched = false;

    @FXML
    public void initialize() {
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        confirmTextField.textProperty().bindBidirectional(confirmPasswordField.textProperty());
        
        // Setup real-time validation
        passwordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                passwordRulesBox.setVisible(true);
                passwordRulesBox.setManaged(true);
                // Expand window to fit the new rules
                if (passwordField.getScene() != null && passwordField.getScene().getWindow() != null) {
                    passwordField.getScene().getWindow().sizeToScene();
                }
            }
        });

        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            validatePassword(newVal);
            checkPasswordsMatch();
            updateRegisterButtonState();
        });

        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            checkPasswordsMatch();
            updateRegisterButtonState();
        });

        // Basic form validation for button state
        nameField.textProperty().addListener((o, old, n) -> updateRegisterButtonState());
        usernameField.textProperty().addListener((o, old, n) -> updateRegisterButtonState());
        emailField.textProperty().addListener((o, old, n) -> updateRegisterButtonState());
    }

    private void validatePassword(String password) {
        if (password == null) password = "";

        boolean length = password.length() >= 8;
        boolean upper = password.matches(".*[A-Z].*");
        boolean lower = password.matches(".*[a-z].*");
        boolean digit = password.matches(".*[0-9].*");
        boolean special = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        boolean noSpace = !password.contains(" ");

        updateRuleUI(ruleLength, length);
        updateRuleUI(ruleUpper, upper);
        updateRuleUI(ruleLower, lower);
        updateRuleUI(ruleNumber, digit);
        updateRuleUI(ruleSpecial, special);
        updateRuleUI(ruleNoSpace, noSpace);

        this.isPasswordValid = length && upper && lower && digit && special && noSpace;
    }

    private void updateRuleUI(javafx.scene.control.Label label, boolean passed) {
        if (passed) {
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #22c55e;"); // Green
            label.setText(label.getText().replace("•", "✓"));
        } else {
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #ff4d4d;"); // Red
            label.setText(label.getText().replace("✓", "•"));
        }
    }

    private void updateRegisterButtonState() {
        boolean fieldsFilled = !nameField.getText().trim().isEmpty() &&
                               !usernameField.getText().trim().isEmpty() &&
                               !emailField.getText().trim().isEmpty();
        
        registerButton.setDisable(!(fieldsFilled && isPasswordValid && isPasswordMatched));
    }

    private void checkPasswordsMatch() {
        String p1 = passwordField.getText();
        String p2 = confirmPasswordField.getText();
        
        if (p2 == null || p2.isEmpty()) {
            matchLabel.setVisible(false);
            matchLabel.setManaged(false);
            isPasswordMatched = false;
            return;
        }

        boolean matched = p1 != null && p1.equals(p2);
        matchLabel.setVisible(true);
        matchLabel.setManaged(true);
        
        if (matched) {
            matchLabel.setText("✓ Passwords match");
            matchLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #22c55e;");
        } else {
            matchLabel.setText("✕ Passwords do not match");
            matchLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #ff4d4d;");
        }
        
        this.isPasswordMatched = matched;
    }

    @FXML
    private void handleRegister() {
        try {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();

            // 1. Email Format Validation
            if (!ValidationUtils.isValidEmail(email)) {
                AlertHelper.showError("Invalid Email", "Please enter a valid email address (e.g., user@example.com).");
                return;
            }

            // 2. Validate Other Info
            authService.validateRegistrationInfo(name, email, password);

            // 3. Generate and Send OTP
            OTPService otpService = OTPService.getInstance();
            EmailService emailService = EmailService.getInstance();
            
            String otp = otpService.generateOTP(email);
            emailService.sendOtp(email, otp);

            // 4. Prompt for OTP Verification using the new Dialog
            OtpDialogController controller = SceneManager.getInstance().openDialog(
                SceneManager.Screen.OTP_DIALOG, 
                "Email Verification",
                c -> c.initData(email)
            );

            if (controller != null && controller.isVerified()) {
                // 5. Complete Registration
                System.out.println("Registration: OTP Verified, completing user creation...");
                authService.completeRegistration(name, username, email, password, address, phone);
                
                AlertHelper.showInfo("Registration Successful", "Welcome " + name + "!\nYour account has been created. You can now log in.");
                SceneManager.getInstance().switchTo(SceneManager.Screen.LOGIN);
            }
        } catch (AuthException e) {
            AlertHelper.showError("Registration Failed", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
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
        confirmPasswordField.setVisible(visible);
        confirmPasswordField.setManaged(visible);
        
        showPasswordButton.setText(visible ? "👁" : "🔒");
    }
}
