package com.gamestore.service;

import com.gamestore.dao.CartDao;
import com.gamestore.dao.GameDao;
import com.gamestore.exception.GameStoreException;
import com.gamestore.exception.StockException;
import com.gamestore.model.Cart;
import com.gamestore.model.Game;

public class CartService {

    private final CartDao cartDao;
    private final GameDao gameDao;

    public CartService() {
        this.cartDao = new CartDao();
        this.gameDao = new GameDao();
    }

    public Cart getCart(int customerId) {
        return cartDao.findByCustomerId(customerId);
    }

    public void addToCart(int customerId, int gameId, int quantity) {
        if (quantity <= 0) throw new GameStoreException("Quantity must be at least 1.");

        Game game = gameDao.findById(gameId);
        if (game == null) throw new GameStoreException("Game not found.");
        if (!game.isPublished()) throw new GameStoreException("This game is not available.");
        if (game.getStock() < quantity)
            throw new StockException("Only " + game.getStock() + " unit(s) in stock.");

        Cart cart = cartDao.findByCustomerId(customerId);
        cartDao.addItem(cart.getId(), gameId, quantity);
    }

    public void updateQuantity(int cartItemId, int quantity) {
        if (quantity <= 0) throw new GameStoreException("Quantity must be at least 1.");
        cartDao.updateItemQuantity(cartItemId, quantity);
    }

    public void removeItem(int cartItemId) {
        cartDao.removeItem(cartItemId);
    }

    public void clearCart(int customerId) {
        Cart cart = cartDao.findByCustomerId(customerId);
        cartDao.clearCart(cart.getId());
    }
}
