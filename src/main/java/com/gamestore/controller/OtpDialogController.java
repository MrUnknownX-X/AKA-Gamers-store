package com.gamestore.controller;

import com.gamestore.service.EmailService;
import com.gamestore.service.OTPService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class OtpDialogController {

    @FXML private Label instructionText;
    @FXML private TextField otpField;
    @FXML private Label errorLabel;
    @FXML private Button verifyButton;
    @FXML private Hyperlink resendLink;
    @FXML private Label timerLabel;

    private String userEmail;
    private boolean verified = false;
    private final OTPService otpService = OTPService.getInstance();
    private final EmailService emailService = EmailService.getInstance();
    private Timeline timerTimeline;

    @FXML
    public void initialize() {
        System.out.println("OTP Controller: initialize() called.");
        
        // Safety check for FXML injection
        if (otpField == null || verifyButton == null) {
            System.err.println("CRITICAL ERROR: FXML fields not injected! Check fx:id in otp_dialog.fxml");
            return;
        }

        // Bind actions programmatically for better reliability
        verifyButton.setOnAction(e -> handleVerify());
        resendLink.setOnAction(e -> handleResend());
        
        // Ensure field is ready
        otpField.setEditable(true);
        otpField.setDisable(false);
    }

    public void initData(String email) {
        System.out.println("OTP Controller: initData() called for " + email);
        this.userEmail = email;
        
        if (instructionText != null) {
            instructionText.setText("Code sent to: " + email);
        }
        
        if (otpField != null) {
            otpField.requestFocus();
        }
        
        startResendTimer();
    }

    private void handleVerify() {
        System.out.println("OTP Controller: handleVerify() triggered.");
        String input = otpField.getText().trim();
        
        if (input.length() != 6 || !input.matches("\\d+")) {
            showError("Enter a 6-digit number.");
            return;
        }

        if (otpService.verifyOTP(userEmail, input)) {
            System.out.println("OTP Controller: Verification SUCCESS.");
            verified = true;
            if (timerTimeline != null) timerTimeline.stop();
            closeDialog();
        } else {
            System.out.println("OTP Controller: Verification FAILED.");
            showError("Invalid code.");
            otpField.clear();
        }
    }

    private void handleResend() {
        System.out.println("OTP Controller: handleResend() triggered.");
        if (otpService.canResend(userEmail)) {
            String newOtp = otpService.generateOTP(userEmail);
            emailService.sendOtp(userEmail, newOtp);
            errorLabel.setVisible(false);
            otpField.clear();
            startResendTimer();
        }
    }

    private void startResendTimer() {
        if (resendLink == null || timerLabel == null) return;
        
        resendLink.setDisable(true);
        timerLabel.setVisible(true);
        
        if (timerTimeline != null) timerTimeline.stop();

        timerTimeline = new Timeline();
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(1), event -> {
            long waitTime = otpService.getResendWaitTime(userEmail);
            if (waitTime <= 0) {
                resendLink.setDisable(false);
                timerLabel.setVisible(false);
                timerTimeline.stop();
            } else {
                timerLabel.setText("(" + waitTime + "s)");
            }
        });
        
        timerTimeline.getKeyFrames().add(keyFrame);
        timerTimeline.play();
    }

    private void showError(String message) {
        com.gamestore.util.AlertHelper.showError("Verification Error", message);
    }

    private void closeDialog() {
        Stage stage = (Stage) verifyButton.getScene().getWindow();
        stage.close();
    }

    public boolean isVerified() {
        return verified;
    }
}
