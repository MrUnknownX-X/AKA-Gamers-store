package com.gamestore.model;

public class OrderItem {

    private int id;
    private int orderId;
    private Game game;
    private int quantity;
    private double priceAtPurchase;

    public OrderItem() {}

    public OrderItem(int id, int orderId, Game game, int quantity, double priceAtPurchase) {
        this.id = id;
        this.orderId = orderId;
        this.game = game;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public double getSubtotal() {
        return priceAtPurchase * quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(double priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }
}
