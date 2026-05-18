package com.gamestore.controller;

import com.gamestore.model.Order;
import com.gamestore.model.OrderItem;
import com.gamestore.service.OrderService;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.List;

public class OrderHistoryController {

    @FXML private ListView<Order> ordersListView;

    private final OrderService orderService = new OrderService();

    @FXML
    public void initialize() {
        int customerId = SessionManager.getInstance().getCurrentUser().getId();
        List<Order> orders = orderService.getOrdersByCustomer(customerId);
        ordersListView.getItems().setAll(orders);

        ordersListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Order order, boolean empty) {
                super.updateItem(order, empty);
                if (empty || order == null) {
                    setText(null);
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Order #").append(order.getId())
                      .append("  [").append(order.getStatus()).append("]")
                      .append("  —  $").append(String.format("%.2f", order.getTotalAmount()))
                      .append("\n");
                    for (OrderItem item : order.getItems()) {
                        sb.append("  • ").append(item.getGame().getTitle())
                          .append(" x").append(item.getQuantity())
                          .append(" @ $").append(String.format("%.2f", item.getPriceAtPurchase()))
                          .append("\n");
                    }
                    setText(sb.toString().trim());
                }
            }
        });
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
    }
}
