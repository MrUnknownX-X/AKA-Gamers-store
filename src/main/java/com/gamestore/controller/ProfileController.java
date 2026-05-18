package com.gamestore.controller;

import com.gamestore.dao.UserDao;
import com.gamestore.exception.AuthException;
import com.gamestore.model.Order;
import com.gamestore.model.OrderItem;
import com.gamestore.model.SystemUser;
import com.gamestore.service.AuthService;
import com.gamestore.service.OrderService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.mindrot.jbcrypt.BCrypt;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProfileController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private Label joinedLabel;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML private ListView<Order> ordersListView;

    private final UserDao userDao = new UserDao();
    private final AuthService authService = new AuthService();
    private final OrderService orderService = new OrderService();

    @FXML
    public void initialize() {
        SystemUser user = SessionManager.getInstance().getCurrentUser();
        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        if (user.getCreatedAt() != null) {
            joinedLabel.setText(user.getCreatedAt().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        }

        loadOrders(user.getId());
    }

    private void loadOrders(int customerId) {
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
    private void handleUpdateProfile() {
        SystemUser user = SessionManager.getInstance().getCurrentUser();
        String newName = nameField.getText().trim();
        if (newName.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Name cannot be empty.");
            return;
        }
        
        user.setName(newName);
        userDao.update(user);
        AlertHelper.showInfo("Success", "Profile updated successfully.");
    }

    @FXML
    private void handleChangePassword() {
        SystemUser user = SessionManager.getInstance().getCurrentUser();
        String oldPass = oldPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "All password fields are required.");
            return;
        }

        SystemUser dbUser = userDao.findByEmail(user.getEmail());
        if (!BCrypt.checkpw(oldPass, dbUser.getPassword())) {
            AlertHelper.showError("Auth Error", "Incorrect current password.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            AlertHelper.showWarning("Validation Error", "New passwords do not match.");
            return;
        }

        try {
            authService.validateRegistrationInfo(user.getName(), "dummy@email.com", newPass); // just to reuse password regex
        } catch (AuthException e) {
            AlertHelper.showError("Weak Password", e.getMessage());
            return;
        }

        String hashed = BCrypt.hashpw(newPass, BCrypt.gensalt());
        userDao.updatePassword(user.getId(), hashed);
        
        oldPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        
        AlertHelper.showInfo("Success", "Password changed successfully.");
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
    }
}
