package com.gamestore.dao;

import com.gamestore.exception.DatabaseException;
import com.gamestore.model.Cart;
import com.gamestore.model.CartItem;
import com.gamestore.model.Game;
import com.gamestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDao {

    public Cart findByCustomerId(int customerId) {
        String sql = "SELECT * FROM carts WHERE customer_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Cart cart = new Cart(rs.getInt("id"), customerId);
                cart.setItems(findItemsByCartId(cart.getId()));
                return cart;
            } else {
                return createCart(customerId);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch cart", e);
        }
    }

    private Cart createCart(int customerId) {
        String sql = "INSERT INTO carts (customer_id) VALUES (?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return new Cart(keys.getInt(1), customerId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create cart", e);
        }
        throw new DatabaseException("Failed to create cart for customer " + customerId);
    }

    private List<CartItem> findItemsByCartId(int cartId) {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT ci.*, g.id AS gid, g.title, g.genre, g.price, g.discount, " +
                     "g.stock, g.image_url, g.description, g.published " +
                     "FROM cart_items ci JOIN games g ON ci.game_id = g.id WHERE ci.cart_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Game game = mapGame(rs);
                CartItem item = new CartItem(rs.getInt("id"), cartId, game, rs.getInt("quantity"));
                items.add(item);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch cart items", e);
        }
        return items;
    }

    public void addItem(int cartId, int gameId, int quantity) {
        String check = "SELECT id, quantity FROM cart_items WHERE cart_id = ? AND game_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(check)) {
            ps.setInt(1, cartId);
            ps.setInt(2, gameId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int newQty = rs.getInt("quantity") + quantity;
                updateItemQuantity(rs.getInt("id"), newQty);
            } else {
                insertItem(cartId, gameId, quantity);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add item to cart", e);
        }
    }

    private void insertItem(int cartId, int gameId, int quantity) {
        String sql = "INSERT INTO cart_items (cart_id, game_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.setInt(2, gameId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert cart item", e);
        }
    }

    public void updateItemQuantity(int cartItemId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update cart item quantity", e);
        }
    }

    public void removeItem(int cartItemId) {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to remove cart item", e);
        }
    }

    public void clearCart(int cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to clear cart", e);
        }
    }

    private Game mapGame(ResultSet rs) throws SQLException {
        Game g = new Game();
        g.setId(rs.getInt("gid"));
        g.setTitle(rs.getString("title"));
        g.setGenre(rs.getString("genre"));
        g.setPrice(rs.getDouble("price"));
        g.setDiscount(rs.getDouble("discount"));
        g.setStock(rs.getInt("stock"));
        g.setImageUrl(rs.getString("image_url"));
        g.setDescription(rs.getString("description"));
        g.setPublished(rs.getBoolean("published"));
        return g;
    }
}
