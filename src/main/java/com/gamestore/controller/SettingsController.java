package com.gamestore.controller;

import com.gamestore.model.UserSettings;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import com.gamestore.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ToggleButton;

public class SettingsController {

    @FXML private ToggleButton themeToggle;
    @FXML private CheckBox compactViewCheckBox;
    @FXML private CheckBox notificationsCheckBox;

    private UserSettings currentSettings;

    @FXML
    public void initialize() {
        currentSettings = SessionManager.getInstance().getUserSettings();
        if (currentSettings == null) {
            currentSettings = new UserSettings(SessionManager.getInstance().getCurrentUser().getId(), "DARK", true, false);
        }

        // Load values into UI
        themeToggle.setSelected("DARK".equals(currentSettings.getTheme()));
        updateThemeToggleButtonText();
        compactViewCheckBox.setSelected(currentSettings.isCompactView());
        notificationsCheckBox.setSelected(currentSettings.isNotificationsEnabled());
    }

    @FXML
    private void handleThemeToggle() {
        updateThemeToggleButtonText();
        // Preview theme change
        ThemeManager.getInstance().setDarkMode(themeToggle.isSelected());
        ThemeManager.getInstance().applyTheme(themeToggle.getScene());
    }

    private void updateThemeToggleButtonText() {
        themeToggle.setText(themeToggle.isSelected() ? "Dark Mode: ON" : "Dark Mode: OFF");
    }

    @FXML
    private void handleSave() {
        currentSettings.setTheme(themeToggle.isSelected() ? "DARK" : "LIGHT");
        currentSettings.setCompactView(compactViewCheckBox.isSelected());
        currentSettings.setNotificationsEnabled(notificationsCheckBox.isSelected());

        SessionManager.getInstance().updateSettings(currentSettings);
        AlertHelper.showInfo("Settings Saved", "Your preferences have been saved to the database.");
    }

    @FXML
    private void handleBack() {
        com.gamestore.model.SystemUser user = SessionManager.getInstance().getCurrentUser();
        if (user != null && user.getRole() == com.gamestore.model.UserRole.CUSTOMER) {
            SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
        } else {
            SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
        }
    }
}
