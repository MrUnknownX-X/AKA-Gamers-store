package com.gamestore.model;

public class CartItem {

    private int id;
    private int cartId;
    private Game game;
    private int quantity;

    public CartItem() {}

    public CartItem(int id, int cartId, Game game, int quantity) {
        this.id = id;
        this.cartId = cartId;
        this.game = game;
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return game.getDiscountedPrice() * quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCartId() { return cartId; }
    public void setCartId(int cartId) { this.cartId = cartId; }

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
