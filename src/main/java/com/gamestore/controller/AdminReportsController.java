package com.gamestore.controller;

import com.gamestore.service.ReportService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AdminReportsController {

    @FXML private ComboBox<String>                         periodComboBox;
    @FXML private DatePicker                               referenceDatePicker;
    @FXML private TableView<Map<String, Object>>           salesTable;
    @FXML private TableColumn<Map<String, Object>, String> periodCol;
    @FXML private TableColumn<Map<String, Object>, Double> revenueCol;
    @FXML private TableColumn<Map<String, Object>, Integer> ordersCol;
    @FXML private Label                                    revenueLabel;
    @FXML private Label                                    salesCountLabel;
    @FXML private Label                                    lowStockLabel;

    private final ReportService reportService = new ReportService();

    @FXML
    public void initialize() {
        periodComboBox.getItems().addAll("All Time", "This Month", "This Year");
        periodComboBox.getSelectionModel().selectFirst();
        referenceDatePicker.setValue(LocalDate.now());

        periodCol.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().get("date"))));
        revenueCol.setCellValueFactory(data ->
                new SimpleDoubleProperty((Double) data.getValue().get("total")).asObject());
        ordersCol.setCellValueFactory(data ->
                new SimpleIntegerProperty((int) data.getValue().get("id")).asObject());

        loadReport();
    }

    @FXML
    private void handleApplyFilter() {
        loadReport();
    }

    @FXML
    private void handleGeneratePDF() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save PDF Report");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("SalesReport_" + LocalDate.now() + ".pdf");
        
        java.io.File file = fileChooser.showSaveDialog(periodComboBox.getScene().getWindow());
        if (file != null) {
            try {
                // To keep it simple, we use the OrderDao to get all orders and export them
                java.util.List<com.gamestore.model.Order> orders = new com.gamestore.dao.OrderDao().findAll();
                com.gamestore.util.PdfExportUtil.exportOrdersToPdf(file, orders);
                AlertHelper.showInfo("Success", "PDF report generated successfully.");
            } catch (Exception e) {
                AlertHelper.showError("Error", "Failed to generate PDF report: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
    }

    private void loadReport() {
        List<Map<String, Object>> rows = reportService.getSalesRows();
        salesTable.getItems().setAll(rows);

        revenueLabel.setText(String.format("$%.2f", reportService.getTotalRevenue()));
        salesCountLabel.setText(String.valueOf(reportService.getTotalOrders()));

        long lowStock = reportService.getInventory().values().stream()
                .filter(s -> s < 5).count();
        lowStockLabel.setText(String.valueOf(lowStock));
    }
}
