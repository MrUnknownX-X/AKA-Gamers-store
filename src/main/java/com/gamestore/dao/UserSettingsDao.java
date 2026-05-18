package com.gamestore.dao;

import com.gamestore.model.UserSettings;
import com.gamestore.util.DBConnection;
import java.sql.*;

public class UserSettingsDao {

    public UserSettings findByUserId(int userId) {
        String sql = "SELECT * FROM user_settings WHERE user_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new UserSettings(
                    rs.getInt("user_id"),
                    rs.getString("theme"),
                    rs.getBoolean("notifications_enabled"),
                    rs.getBoolean("compact_view")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Default settings if none found
        return new UserSettings(userId, "DARK", true, false);
    }

    public void saveOrUpdate(UserSettings settings) {
        String sql = "INSERT INTO user_settings (user_id, theme, notifications_enabled, compact_view) " +
                     "VALUES (?, ?, ?, ?) ON CONFLICT(user_id) DO UPDATE SET " +
                     "theme=excluded.theme, notifications_enabled=excluded.notifications_enabled, " +
                     "compact_view=excluded.compact_view";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, settings.getUserId());
            ps.setString(2, settings.getTheme());
            ps.setBoolean(3, settings.isNotificationsEnabled());
            ps.setBoolean(4, settings.isCompactView());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
