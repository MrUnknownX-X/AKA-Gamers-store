package com.gamestore.controller;

import com.gamestore.service.ReportService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AdminDashboardController {

    @FXML private Label revenueLabel;
    @FXML private Label ordersLabel;
    @FXML private Label lowStockLabel;

    private final ReportService reportService = new ReportService();

    @FXML
    public void initialize() {
        refreshMetrics();
    }

    private void refreshMetrics() {
        revenueLabel.setText(String.format("$%.2f", reportService.getTotalRevenue()));
        ordersLabel.setText(String.valueOf(reportService.getTotalOrders()));
        long lowStock = reportService.getInventory().values().stream()
                .filter(stock -> stock < 5).count();
        lowStockLabel.setText(String.valueOf(lowStock));
    }

    @FXML
    private void handleOverview() {
        refreshMetrics();
    }

    @FXML
    private void handleManageGames() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_GAMES);
    }

    @FXML
    private void handleManageOrders() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_ORDERS);
    }

    @FXML
    private void handleViewReports() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_REPORTS);
    }

    @FXML
    private void handleUserManagement() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_USERS);
    }

    @FXML
    private void handleSettings() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.SETTINGS);
    }

    @FXML
    private void handleLogout() {
        if (!AlertHelper.showConfirmation("Logout", "Are you sure you want to logout?")) return;
        SessionManager.getInstance().logout();
        SceneManager.getInstance().switchTo(SceneManager.Screen.LOGIN);
    }
}
