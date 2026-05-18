package com.gamestore.service;

import com.gamestore.dao.CartDao;
import com.gamestore.dao.GameDao;
import com.gamestore.dao.OrderDao;
import com.gamestore.exception.DatabaseException;
import com.gamestore.exception.GameStoreException;
import com.gamestore.exception.StockException;
import com.gamestore.model.*;

import java.util.ArrayList;
import java.util.List;

public class OrderService {

    private final OrderDao orderDao;
    private final CartDao  cartDao;
    private final GameDao  gameDao;

    public OrderService() {
        this.orderDao = new OrderDao();
        this.cartDao  = new CartDao();
        this.gameDao  = new GameDao();
    }

    public Order placeOrder(int customerId) {
        Cart cart = cartDao.findByCustomerId(customerId);
        if (cart.getItems().isEmpty())
            throw new GameStoreException("Cannot place an order with an empty cart.");

        try {
            com.gamestore.util.DBConnection.beginTransaction();
            
            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cart.getItems()) {
                Game game = gameDao.findById(cartItem.getGame().getId());
                if (game == null)
                    throw new GameStoreException("Game no longer available: " + cartItem.getGame().getTitle());
                if (game.getStock() < cartItem.getQuantity())
                    throw new StockException("Insufficient stock for: " + game.getTitle() +
                            " (requested " + cartItem.getQuantity() + ", available " + game.getStock() + ")");

                OrderItem item = new OrderItem(0, 0, game, cartItem.getQuantity(), game.getDiscountedPrice());
                orderItems.add(item);
            }

            Order order = new Order(0, customerId);
            order.setItems(orderItems);
            order.setStatus(OrderStatus.PENDING);
            orderDao.save(order);

            for (OrderItem item : orderItems) {
                Game game = item.getGame();
                game.setStock(game.getStock() - item.getQuantity());
                gameDao.update(game);
            }

            cartDao.clearCart(cart.getId());
            com.gamestore.util.DBConnection.commitTransaction();
            return order;
        } catch (Exception e) {
            com.gamestore.util.DBConnection.rollbackTransaction();
            if (e instanceof GameStoreException) throw (GameStoreException) e;
            throw new DatabaseException("Failed to place order due to an error.", e);
        }
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        return orderDao.findByCustomerId(customerId);
    }

    public List<Order> getAllOrders() {
        return orderDao.findAll();
    }

    public Order getOrderById(int orderId) {
        Order order = orderDao.findById(orderId);
        if (order == null) throw new GameStoreException("Order not found with id: " + orderId);
        return order;
    }

    public void updateOrderStatus(int orderId, OrderStatus status) {
        orderDao.updateStatus(orderId, status);
    }
}
