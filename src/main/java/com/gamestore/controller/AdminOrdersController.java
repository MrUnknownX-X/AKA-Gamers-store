package com.gamestore.controller;

import com.gamestore.dao.OrderDao;
import com.gamestore.model.Order;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.PdfExportUtil;
import com.gamestore.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import com.gamestore.model.OrderStatus;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class AdminOrdersController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> idCol;
    @FXML private TableColumn<Order, Integer> customerCol;
    @FXML private TableColumn<Order, Double> amountCol;
    @FXML private TableColumn<Order, String> statusCol;
    @FXML private TableColumn<Order, String> dateCol;

    private final OrderDao orderDao = new OrderDao();
    private List<Order> allOrders;

    @FXML
    public void initialize() {
        statusComboBox.getItems().addAll("PENDING", "COMPLETED", "CANCELLED");

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().name()));
        dateCol.setCellValueFactory(data -> {
            if (data.getValue().getCreatedAt() == null) return new SimpleStringProperty("—");
            return new SimpleStringProperty(data.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        });

        loadOrders();
    }

    private void loadOrders() {
        allOrders = orderDao.findAll();
        ordersTable.getItems().setAll(allOrders);
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            ordersTable.getItems().setAll(allOrders);
            return;
        }
        List<Order> filtered = allOrders.stream()
                .filter(o -> String.valueOf(o.getId()).contains(keyword) || String.valueOf(o.getCustomerId()).contains(keyword))
                .collect(Collectors.toList());
        ordersTable.getItems().setAll(filtered);
    }

    @FXML
    private void handleUpdateStatus() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        String newStatusStr = statusComboBox.getValue();

        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select an order to update.");
            return;
        }
        if (newStatusStr == null) {
            AlertHelper.showWarning("No Status", "Please select a status from the dropdown.");
            return;
        }

        try {
            OrderStatus newStatus = OrderStatus.valueOf(newStatusStr);
            orderDao.updateStatus(selected.getId(), newStatus);
            AlertHelper.showInfo("Status Updated", "Order #" + selected.getId() + " status changed to " + newStatusStr);
            loadOrders();
        } catch (Exception e) {
            AlertHelper.showError("Update Failed", "Failed to update order status: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Orders PDF Report");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("OrdersReport_" + LocalDate.now() + ".pdf");
        
        File file = fileChooser.showSaveDialog(ordersTable.getScene().getWindow());
        if (file != null) {
            try {
                PdfExportUtil.exportOrdersToPdf(file, ordersTable.getItems());
                AlertHelper.showInfo("Success", "Orders PDF report generated successfully.");
            } catch (Exception e) {
                AlertHelper.showError("Error", "Failed to generate PDF report: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
    }
}
