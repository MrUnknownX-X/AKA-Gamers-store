package com.gamestore.dao;

import com.gamestore.exception.DatabaseException;
import com.gamestore.model.*;
import com.gamestore.util.DBConnection;

import java.sql.*;
import java.util.*;

public class OrderDao {

    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = """
                SELECT o.id, o.customer_id, o.status, o.created_at,
                       oi.id as item_id, oi.game_id, oi.quantity, oi.price_at_purchase,
                       g.title as game_title
                FROM orders o
                LEFT JOIN order_items oi ON o.id = oi.order_id
                LEFT JOIN games g ON oi.game_id = g.id
                ORDER BY o.created_at DESC
                """;
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            Map<Integer, Order> orderMap = new LinkedHashMap<>();
            while (rs.next()) {
                int orderId = rs.getInt("id");
                Order order = orderMap.get(orderId);
                if (order == null) {
                    order = mapOrder(rs);
                    orderMap.put(orderId, order);
                }
                if (rs.getObject("item_id") != null) {
                    OrderItem item = mapOrderItem(rs);
                    order.getItems().add(item);
                }
            }
            orders.addAll(orderMap.values());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch orders", e);
        }
        return orders;
    }

    public Order findById(int id) {
        String sql = """
                SELECT o.id, o.customer_id, o.status, o.created_at,
                       oi.id as item_id, oi.game_id, oi.quantity, oi.price_at_purchase,
                       g.title as game_title
                FROM orders o
                LEFT JOIN order_items oi ON o.id = oi.order_id
                LEFT JOIN games g ON oi.game_id = g.id
                WHERE o.id = ?
                """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            Order order = null;
            while (rs.next()) {
                if (order == null) {
                    order = mapOrder(rs);
                }
                if (rs.getObject("item_id") != null) {
                    OrderItem item = mapOrderItem(rs);
                    order.getItems().add(item);
                }
            }
            return order;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch order by id", e);
        }
    }

    public List<Order> findByCustomerId(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = """
                SELECT o.id, o.customer_id, o.status, o.created_at,
                       oi.id as item_id, oi.game_id, oi.quantity, oi.price_at_purchase,
                       g.title as game_title
                FROM orders o
                LEFT JOIN order_items oi ON o.id = oi.order_id
                LEFT JOIN games g ON oi.game_id = g.id
                WHERE o.customer_id = ?
                ORDER BY o.created_at DESC
                """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            Map<Integer, Order> orderMap = new LinkedHashMap<>();
            while (rs.next()) {
                int orderId = rs.getInt("id");
                Order order = orderMap.get(orderId);
                if (order == null) {
                    order = mapOrder(rs);
                    orderMap.put(orderId, order);
                }
                if (rs.getObject("item_id") != null) {
                    OrderItem item = mapOrderItem(rs);
                    order.getItems().add(item);
                }
            }
            orders.addAll(orderMap.values());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch orders by customer", e);
        }
        return orders;
    }

    public void save(Order order) {
        String sql = "INSERT INTO orders (customer_id, status) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getCustomerId());
            ps.setString(2, order.getStatus().name());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                order.setId(keys.getInt(1));
                for (OrderItem item : order.getItems()) {
                    item.setOrderId(order.getId());
                    saveOrderItem(item);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save order", e);
        }
    }

    public void updateStatus(int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update order status", e);
        }
    }

    private void saveOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, game_id, quantity, price_at_purchase) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getGame().getId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getPriceAtPurchase());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) item.setId(keys.getInt(1));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save order item", e);
        }
    }

    private List<OrderItem> findItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, g.id AS gid, g.title, g.genre, g.price, g.discount, " +
                     "g.stock, g.image_url, g.description, g.published " +
                     "FROM order_items oi JOIN games g ON oi.game_id = g.id WHERE oi.order_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Game game = new Game();
                game.setId(rs.getInt("gid"));
                game.setTitle(rs.getString("title"));
                game.setPrice(rs.getDouble("price"));
                game.setDiscount(rs.getDouble("discount"));
                game.setStock(rs.getInt("stock"));
                
                OrderItem item = new OrderItem(
                    rs.getInt("id"), orderId, game,
                    rs.getInt("quantity"), rs.getDouble("price_at_purchase")
                );
                items.add(item);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch order items", e);
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) o.setCreatedAt(ts.toLocalDateTime());
        return o;
    }

    private OrderItem mapOrderItem(ResultSet rs) throws SQLException {
        Game game = new Game();
        game.setId(rs.getInt("game_id"));
        game.setTitle(rs.getString("game_title"));
        return new OrderItem(
            rs.getInt("item_id"), rs.getInt("id"), game,
            rs.getInt("quantity"), rs.getDouble("price_at_purchase")
        );
    }
}
