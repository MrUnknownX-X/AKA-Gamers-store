package com.gamestore.dao;

import com.gamestore.exception.DatabaseException;
import com.gamestore.model.Review;
import com.gamestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao {

    public List<Review> findByGameId(int gameId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE game_id = ? ORDER BY created_at DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) reviews.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch reviews for game", e);
        }
        return reviews;
    }

    public Review findByGameAndCustomer(int gameId, int customerId) {
        String sql = "SELECT * FROM reviews WHERE game_id = ? AND customer_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ps.setInt(2, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch review", e);
        }
        return null;
    }

    public List<Review> findByCustomerId(int customerId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE customer_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) reviews.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch reviews by customer", e);
        }
        return reviews;
    }

    public double getAverageRating(int gameId) {
        String sql = "SELECT AVG(rating) FROM reviews WHERE game_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to calculate average rating", e);
        }
        return 0.0;
    }

    public void save(Review review) {
        String sql = "INSERT INTO reviews (game_id, customer_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getGameId());
            ps.setInt(2, review.getCustomerId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) review.setId(keys.getInt(1));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save review", e);
        }
    }

    public void update(Review review) {
        String sql = "UPDATE reviews SET rating = ?, comment = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, review.getRating());
            ps.setString(2, review.getComment());
            ps.setInt(3, review.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update review", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete review", e);
        }
    }

    private Review map(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setGameId(rs.getInt("game_id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    }
}
