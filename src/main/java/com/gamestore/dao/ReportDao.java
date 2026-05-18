package com.gamestore.dao;

import com.gamestore.exception.DatabaseException;
import com.gamestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDao {

    public double getTotalRevenue() {
        String sql = "SELECT SUM(oi.quantity * oi.price_at_purchase) " +
                     "FROM order_items oi JOIN orders o ON oi.order_id = o.id " +
                     "WHERE o.status = 'COMPLETED'";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total revenue", e);
        }
        return 0.0;
    }

    public int getTotalOrders() {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = 'COMPLETED'";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total orders", e);
        }
        return 0;
    }

    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total users", e);
        }
        return 0;
    }

    public int getTotalGames() {
        String sql = "SELECT COUNT(*) FROM games WHERE published = 1";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total games", e);
        }
        return 0;
    }

    /** Returns top N games by units sold: title → units sold */
    public Map<String, Integer> getMostDemanded(int limit) {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT g.title, SUM(oi.quantity) AS units " +
                     "FROM order_items oi " +
                     "JOIN games g ON oi.game_id = g.id " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "WHERE o.status = 'COMPLETED' " +
                     "GROUP BY g.id, g.title ORDER BY units DESC LIMIT ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.put(rs.getString("title"), rs.getInt("units"));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get most demanded games", e);
        }
        return result;
    }

    /** Returns inventory: title → stock remaining */
    public Map<String, Integer> getInventory() {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT title, stock FROM games ORDER BY stock ASC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.put(rs.getString("title"), rs.getInt("stock"));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get inventory report", e);
        }
        return result;
    }

    /** Returns monthly revenue for the current year: month label → revenue */
    public Map<String, Double> getMonthlySales() {
        Map<String, Double> result = new LinkedHashMap<>();
        String sql = "SELECT strftime('%m', o.created_at) AS month_num, " +
                     "SUM(oi.quantity * oi.price_at_purchase) AS revenue " +
                     "FROM orders o JOIN order_items oi ON o.id = oi.order_id " +
                     "WHERE o.status = 'COMPLETED' AND strftime('%Y', o.created_at) = strftime('%Y', 'now') " +
                     "GROUP BY month_num ORDER BY month_num";
        String[] monthNames = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int m = Integer.parseInt(rs.getString("month_num"));
                result.put(monthNames[m - 1], rs.getDouble("revenue"));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get monthly sales", e);
        }
        return result;
    }

    /** Returns all orders with customer name and total: list of row maps */
    public List<Map<String, Object>> getSalesRows() {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = "SELECT o.id, u.name AS customer, o.status, o.created_at, " +
                     "SUM(oi.quantity * oi.price_at_purchase) AS total " +
                     "FROM orders o " +
                     "JOIN users u ON o.customer_id = u.id " +
                     "JOIN order_items oi ON o.id = oi.order_id " +
                     "GROUP BY o.id, u.name, o.status, o.created_at " +
                     "ORDER BY o.created_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id",       rs.getInt("id"));
                row.put("customer", rs.getString("customer"));
                row.put("status",   rs.getString("status"));
                row.put("date",     rs.getTimestamp("created_at"));
                row.put("total",    rs.getDouble("total"));
                rows.add(row);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get sales rows", e);
        }
        return rows;
    }
}
