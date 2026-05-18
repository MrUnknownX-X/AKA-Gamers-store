package com.gamestore.controller;

import com.gamestore.model.Cart;
import com.gamestore.model.CartItem;
import com.gamestore.model.Order;
import com.gamestore.service.CartService;
import com.gamestore.service.OrderService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CheckoutController {

    @FXML private TextField addressField;
    @FXML private TextField cityField;

    // Payment method selector
    @FXML private ComboBox<String> paymentMethodCombo;

    // Card fields
    @FXML private VBox cardFieldsBox;
    @FXML private TextField cardNameField;
    @FXML private Label cardNameError;
    @FXML private TextField cardNumberField;
    @FXML private Label cardNumberError;
    @FXML private TextField expiryField;
    @FXML private Label expiryError;
    @FXML private TextField cvvField;
    @FXML private Label cvvError;

    // PayPal fields
    @FXML private VBox paypalFieldsBox;
    @FXML private TextField paypalEmailField;
    @FXML private Label paypalEmailError;
    @FXML private PasswordField paypalPasswordField;
    @FXML private Label paypalPasswordError;

    // COD message
    @FXML private VBox codBox;

    @FXML private Button placeOrderButton;

    @FXML private ListView<String> summaryListView;
    @FXML private Label subtotalLabel;
    @FXML private Label totalLabel;

    private final OrderService orderService = new OrderService();
    private final CartService cartService = new CartService();
    private Cart cart;

    private static final String CREDIT_CARD = "Credit Card";
    private static final String DEBIT_CARD  = "Debit Card";
    private static final String PAYPAL      = "PayPal";
    private static final String COD         = "Cash on Delivery";

    @FXML
    public void initialize() {
        int customerId = SessionManager.getInstance().getCurrentUser().getId();
        cart = cartService.getCart(customerId);

        if (cart == null || cart.getItems().isEmpty()) {
            AlertHelper.showWarning("Empty Cart", "Your cart is empty. Returning to catalog.");
            SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
            return;
        }

        loadOrderSummary();
        setupPaymentMethodSelector();
        setupRealTimeValidation();
    }

    private void loadOrderSummary() {
        summaryListView.getItems().clear();
        for (CartItem item : cart.getItems()) {
            summaryListView.getItems().add(
                String.format("%-20s x%d   $%.2f", item.getGame().getTitle(), item.getQuantity(), item.getSubtotal())
            );
        }
        String totalStr = String.format("$%.2f", cart.getTotal());
        subtotalLabel.setText(totalStr);
        totalLabel.setText(totalStr);
    }

    private void setupPaymentMethodSelector() {
        paymentMethodCombo.getItems().addAll(CREDIT_CARD, DEBIT_CARD, PAYPAL, COD);
        paymentMethodCombo.setValue(CREDIT_CARD);
        updatePaymentPanels(CREDIT_CARD);

        paymentMethodCombo.valueProperty().addListener((o, old, method) -> {
            updatePaymentPanels(method);
        });
    }

    private void updatePaymentPanels(String method) {
        boolean isCard   = CREDIT_CARD.equals(method) || DEBIT_CARD.equals(method);
        boolean isPaypal = PAYPAL.equals(method);
        boolean isCod    = COD.equals(method);

        cardFieldsBox.setVisible(isCard);
        cardFieldsBox.setManaged(isCard);
        paypalFieldsBox.setVisible(isPaypal);
        paypalFieldsBox.setManaged(isPaypal);
        codBox.setVisible(isCod);
        codBox.setManaged(isCod);
    }

    private void setupRealTimeValidation() {
        BooleanBinding isFormValid = new BooleanBinding() {
            {
                super.bind(
                    addressField.textProperty(), cityField.textProperty(),
                    paymentMethodCombo.valueProperty(),
                    cardNameField.textProperty(), cardNumberField.textProperty(),
                    expiryField.textProperty(), cvvField.textProperty(),
                    paypalEmailField.textProperty(), paypalPasswordField.textProperty()
                );
            }

            @Override
            protected boolean computeValue() {
                if (addressField.getText().trim().isEmpty() || cityField.getText().trim().isEmpty()) return false;
                String method = paymentMethodCombo.getValue();
                if (method == null) return false;
                if (CREDIT_CARD.equals(method) || DEBIT_CARD.equals(method)) {
                    return validateCardName(false) && validateCardNumber(false)
                        && validateExpiry(false) && validateCvv(false);
                } else if (PAYPAL.equals(method)) {
                    return validatePaypalEmail(false) && validatePaypalPassword(false);
                } else if (COD.equals(method)) {
                    return true;
                }
                return false;
            }
        };

        placeOrderButton.disableProperty().bind(isFormValid.not());

        // Card listeners
        cardNameField.textProperty().addListener((o, old, n)   -> validateCardName(true));
        cardNumberField.textProperty().addListener((o, old, n) -> validateCardNumber(true));
        expiryField.textProperty().addListener((o, old, n)     -> validateExpiry(true));
        cvvField.textProperty().addListener((o, old, n)        -> validateCvv(true));

        // PayPal listeners
        paypalEmailField.textProperty().addListener((o, old, n)    -> validatePaypalEmail(true));
        paypalPasswordField.textProperty().addListener((o, old, n) -> validatePaypalPassword(true));
    }

    // --- Validators ---

    private boolean validateCardName(boolean showUI) {
        String name = cardNameField.getText().trim();
        boolean valid = !name.isEmpty() && name.matches("^[a-zA-Z\\s]{3,}$");
        updateErrorUI(cardNameError, "Invalid name (letters only, min 3)", valid, showUI);
        return valid;
    }

    private boolean validateCardNumber(boolean showUI) {
        String num = cardNumberField.getText().trim();
        boolean valid = num.matches("^\\d{16}$");
        updateErrorUI(cardNumberError, "Must be 16 digits", valid, showUI);
        return valid;
    }

    private boolean validateExpiry(boolean showUI) {
        String val = expiryField.getText().trim();
        if (!val.matches("^(0[1-9]|1[0-2])\\/\\d{2}$")) {
            updateErrorUI(expiryError, "Use MM/YY format", false, showUI);
            return false;
        }
        try {
            YearMonth ym = YearMonth.parse(val, DateTimeFormatter.ofPattern("MM/yy"));
            if (ym.isBefore(YearMonth.now())) {
                updateErrorUI(expiryError, "Card expired", false, showUI);
                return false;
            }
        } catch (DateTimeParseException e) {
            updateErrorUI(expiryError, "Invalid date", false, showUI);
            return false;
        }
        updateErrorUI(expiryError, "", true, showUI);
        return true;
    }

    private boolean validateCvv(boolean showUI) {
        String val = cvvField.getText().trim();
        boolean valid = val.matches("^\\d{3,4}$");
        updateErrorUI(cvvError, "3 or 4 digits", valid, showUI);
        return valid;
    }

    private boolean validatePaypalEmail(boolean showUI) {
        String email = paypalEmailField.getText().trim();
        boolean valid = email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
        updateErrorUI(paypalEmailError, "Enter a valid PayPal email", valid, showUI);
        return valid;
    }

    private boolean validatePaypalPassword(boolean showUI) {
        boolean valid = !paypalPasswordField.getText().isEmpty();
        updateErrorUI(paypalPasswordError, "Password is required", valid, showUI);
        return valid;
    }

    private void updateErrorUI(Label label, String msg, boolean isValid, boolean showUI) {
        if (!isValid && showUI) {
            label.setText(msg);
            label.setVisible(true);
        } else {
            label.setVisible(false);
        }
    }

    // --- Actions ---

    @FXML
    private void handlePlaceOrder() {
        String method = paymentMethodCombo.getValue();
        String confirmMsg = COD.equals(method)
            ? "Place order with Cash on Delivery for " + totalLabel.getText() + "?"
            : "Confirm payment of " + totalLabel.getText() + " via " + method + "?";

        if (!AlertHelper.showConfirmation("Confirm Order", confirmMsg)) return;

        try {
            int customerId = SessionManager.getInstance().getCurrentUser().getId();
            Order order = orderService.placeOrder(customerId);

            String successMsg = COD.equals(method)
                ? "Order #" + order.getId() + " placed!\nPay on delivery. Thank you!"
                : "Order #" + order.getId() + " has been placed.\nThank you for your purchase!";

            AlertHelper.showInfo("Order Successful", successMsg);
            SceneManager.getInstance().switchTo(SceneManager.Screen.PROFILE);
        } catch (Exception e) {
            AlertHelper.showError("Order Failed", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CART);
    }
}