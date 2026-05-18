package com.gamestore.controller;

import com.gamestore.model.Cart;
import com.gamestore.model.CartItem;
import com.gamestore.service.CartService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

public class CartController {

    @FXML private ListView<CartItem> cartListView;
    @FXML private Label              totalLabel;

    private final CartService cartService = new CartService();
    private Cart cart;

    @FXML
    public void initialize() {
        refreshCart();

        cartListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(10);
                    hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    
                    Label titleLabel = new Label(item.getGame().getTitle());
                    titleLabel.setPrefWidth(200);

                    javafx.scene.control.Button minusBtn = new javafx.scene.control.Button("-");
                    minusBtn.setOnAction(e -> {
                        if (item.getQuantity() > 1) {
                            cartService.updateQuantity(item.getId(), item.getQuantity() - 1);
                            refreshCart();
                        }
                    });

                    Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
                    qtyLabel.setPrefWidth(30);
                    qtyLabel.setAlignment(javafx.geometry.Pos.CENTER);

                    javafx.scene.control.Button plusBtn = new javafx.scene.control.Button("+");
                    plusBtn.setOnAction(e -> {
                        if (item.getQuantity() < item.getGame().getStock()) {
                            cartService.updateQuantity(item.getId(), item.getQuantity() + 1);
                            refreshCart();
                        } else {
                            AlertHelper.showWarning("Stock Limit", "Cannot exceed available stock (" + item.getGame().getStock() + ").");
                        }
                    });

                    Label subtotalLabel = new Label(String.format("$%.2f", item.getSubtotal()));
                    subtotalLabel.setPrefWidth(80);

                    javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
                    javafx.scene.layout.HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

                    javafx.scene.control.Button removeBtn = new javafx.scene.control.Button("Remove");
                    removeBtn.getStyleClass().add("danger-button");
                    removeBtn.setOnAction(e -> {
                        cartService.removeItem(item.getId());
                        refreshCart();
                    });

                    hbox.getChildren().addAll(titleLabel, minusBtn, qtyLabel, plusBtn, spacer, subtotalLabel, removeBtn);
                    setGraphic(hbox);
                    setText(null);
                }
            }
        });
    }

    private void refreshCart() {
        int customerId = SessionManager.getInstance().getCurrentUser().getId();
        cart = cartService.getCart(customerId);
        cartListView.getItems().setAll(cart.getItems());
        updateTotal();
    }

    @FXML
    private void handleClearCart() {
        if (!AlertHelper.showConfirmation("Clear Cart", "Remove all items from your cart?")) return;
        cartService.clearCart(SessionManager.getInstance().getCurrentUser().getId());
        cartListView.getItems().clear();
        updateTotal();
    }

    @FXML
    private void handleCheckout() {
        if (cart.getItems().isEmpty()) {
            AlertHelper.showWarning("Empty Cart", "Add at least one game before checking out.");
            return;
        }
        SceneManager.getInstance().switchTo(SceneManager.Screen.CHECKOUT);
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
    }

    private void updateTotal() {
        totalLabel.setText(String.format("$%.2f", cart.getTotal()));
    }
}
