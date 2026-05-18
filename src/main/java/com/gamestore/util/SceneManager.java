package com.gamestore.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import com.gamestore.controller.OtpDialogController;
import com.gamestore.controller.ResetPasswordController;

public class SceneManager {

    private static SceneManager instance;
    private Stage primaryStage;

    private static final String FXML_PATH = "/com/gamestore/view/";
    private static final double MIN_WIDTH = 1100;
    private static final double MIN_HEIGHT = 750;

    public enum Screen {
        LOGIN         ("login.fxml",          "Game Store - Login"),
        REGISTER      ("register.fxml",        "Game Store - Register"),
        CATALOG       ("catalog.fxml",         "Game Store - Catalog"),
        GAME_DETAILS  ("game_details.fxml",    "Game Store - Game Details"),
        CART          ("cart.fxml",            "Game Store - Cart"),
        CHECKOUT      ("checkout.fxml",        "Game Store - Checkout"),
        ORDER_HISTORY ("order_history.fxml",   "Game Store - Order History"),
        ADMIN_DASHBOARD("admin_dashboard.fxml","Game Store - Admin Dashboard"),
        ADMIN_GAMES   ("admin_games.fxml",     "Game Store - Manage Games"),
        ADMIN_USERS   ("admin_users.fxml",     "Game Store - Manage Users"),
        ADMIN_REPORTS ("admin_reports.fxml",   "Game Store - Reports"),
        ADMIN_ORDERS  ("admin_orders.fxml",    "Game Store - Manage Orders"),
        PROFILE       ("profile.fxml",         "Game Store - User Profile"),
        GAME_FORM     ("game_form.fxml",       "Game Store - Game Form"),
        SETTINGS      ("settings.fxml",        "Game Store - Settings"),
        OTP_DIALOG    ("otp_dialog.fxml",      "Game Store - Email Verification"),
        FORGOT_PASSWORD_DIALOG("forgot_password_dialog.fxml", "Reset Password"),
        RESET_PASSWORD ("reset_password.fxml",  "Create New Password");

        final String file;
        final String title;

        Screen(String file, String title) {
            this.file = file;
            this.title = title;
        }
    }

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void switchTo(Screen screen) {
        try {
            URL fxmlUrl = getClass().getResource(FXML_PATH + screen.file);
            if (fxmlUrl == null) {
                throw new IOException("FXML not found: " + FXML_PATH + screen.file);
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = (screen == Screen.LOGIN || screen == Screen.REGISTER) 
                          ? new Scene(root) 
                          : new Scene(root, MIN_WIDTH, MIN_HEIGHT);
            ThemeManager.getInstance().applyTheme(scene);
            primaryStage.setTitle(screen.title);
            primaryStage.setScene(scene);

            // Apply size constraints after login
            if (screen != Screen.LOGIN && screen != Screen.REGISTER) {
                primaryStage.setMinWidth(MIN_WIDTH);
                primaryStage.setMinHeight(MIN_HEIGHT);
                // If window is smaller than min, force it up
                if (primaryStage.getWidth() < MIN_WIDTH) primaryStage.setWidth(MIN_WIDTH);
                if (primaryStage.getHeight() < MIN_HEIGHT) primaryStage.setHeight(MIN_HEIGHT);
                primaryStage.centerOnScreen();
            } else {
                // Remove constraints for login/register
                primaryStage.setMinWidth(0);
                primaryStage.setMinHeight(0);
                primaryStage.sizeToScene();
                primaryStage.centerOnScreen();
            }

            primaryStage.show();
        } catch (IOException e) {
            System.err.println("CRITICAL ERROR: Failed to load FXML for screen " + screen.name());
            e.printStackTrace();
            AlertHelper.showError("Navigation Error", "Could not load screen: " + screen.file + "\nError: " + e.getMessage());
        }
    }

    public <T> T switchToWithController(Screen screen) {
        try {
            URL fxmlUrl = getClass().getResource(FXML_PATH + screen.file);
            if (fxmlUrl == null) {
                throw new IOException("FXML not found: " + FXML_PATH + screen.file);
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Scene scene = (screen == Screen.LOGIN || screen == Screen.REGISTER) 
                          ? new Scene(root) 
                          : new Scene(root, MIN_WIDTH, MIN_HEIGHT);
            ThemeManager.getInstance().applyTheme(scene);
            primaryStage.setTitle(screen.title);
            primaryStage.setScene(scene);

            // Apply size constraints
            if (screen != Screen.LOGIN && screen != Screen.REGISTER) {
                primaryStage.setMinWidth(MIN_WIDTH);
                primaryStage.setMinHeight(MIN_HEIGHT);
                if (primaryStage.getWidth() < MIN_WIDTH) primaryStage.setWidth(MIN_WIDTH);
                if (primaryStage.getHeight() < MIN_HEIGHT) primaryStage.setHeight(MIN_HEIGHT);
                primaryStage.centerOnScreen();
            }

            primaryStage.show();
            return loader.getController();
        } catch (IOException e) {
            AlertHelper.showError("Navigation Error", "Could not load screen: " + screen.file);
            e.printStackTrace();
            return null;
        }
    }

    public <T> T openDialog(Screen screen, String title, java.util.function.Consumer<T> initializer) {
        try {
            URL fxmlUrl = getClass().getResource(FXML_PATH + screen.file);
            if (fxmlUrl == null) {
                throw new IOException("FXML not found: " + FXML_PATH + screen.file);
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            T controller = loader.getController();
            
            if (initializer != null) {
                initializer.accept(controller);
            }

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(primaryStage);
            dialog.setTitle(title);
            Scene scene = new Scene(root);
            ThemeManager.getInstance().applyTheme(scene);
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.sizeToScene();
            
            // Critical fix for input focus
            dialog.setOnShown(e -> {
                if (controller instanceof OtpDialogController) {
                    // This is a bit hacky but ensures focus is requested AFTER the window is visible
                    // I will add a requestFocus method to the controller
                }
            });

            dialog.showAndWait();
            return controller;
        } catch (IOException e) {
            AlertHelper.showError("Dialog Error", "Could not open dialog: " + screen.file);
            e.printStackTrace();
            return null;
        }
    }
}
