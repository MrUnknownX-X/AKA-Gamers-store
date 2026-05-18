package com.gamestore.dao;

import com.gamestore.exception.DatabaseException;
import com.gamestore.model.Game;
import com.gamestore.util.DBConnection;

import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class GameDao {

    public List<Game> findAll() {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) games.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch games", e);
        }
        return games;
    }

    public List<Game> findPublished() {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games WHERE published = 1";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) games.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch published games", e);
        }
        return games;
    }

    public List<String> findAllGenres() {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM games WHERE genre IS NOT NULL AND genre != '' ORDER BY genre";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) genres.add(rs.getString(1));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch genres", e);
        }
        return genres;
    }

    public List<Game> searchByTitle(String keyword) {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games WHERE published = 1 AND title LIKE ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) games.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search games", e);
        }
        return games;
    }

    public Game findById(int id) {
        String sql = "SELECT * FROM games WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find game by id", e);
        }
        return null;
    }

    public void save(Game game) {
        String sql = "INSERT INTO games (title, genre, price, discount, stock, release_date, image_url, trailer_url, description, published) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, game.getTitle());
            ps.setString(2, game.getGenre());
            ps.setDouble(3, game.getPrice());
            ps.setDouble(4, game.getDiscount());
            ps.setInt(5, game.getStock());
            ps.setString(6, formatReleaseDate(game.getReleaseDate()));
            ps.setString(7, game.getImageUrl());
            ps.setString(8, game.getTrailerUrl());
            ps.setString(9, game.getDescription());
            ps.setBoolean(10, game.isPublished());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) game.setId(keys.getInt(1));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save game", e);
        }
    }

    public void update(Game game) {
        String sql = "UPDATE games SET title=?, genre=?, price=?, discount=?, stock=?, " +
                     "release_date=?, image_url=?, trailer_url=?, description=?, published=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, game.getTitle());
            ps.setString(2, game.getGenre());
            ps.setDouble(3, game.getPrice());
            ps.setDouble(4, game.getDiscount());
            ps.setInt(5, game.getStock());
            ps.setString(6, formatReleaseDate(game.getReleaseDate()));
            ps.setString(7, game.getImageUrl());
            ps.setString(8, game.getTrailerUrl());
            ps.setString(9, game.getDescription());
            ps.setBoolean(10, game.isPublished());
            ps.setInt(11, game.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update game", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM games WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete game", e);
        }
    }

    private Game map(ResultSet rs) throws SQLException {
        Game g = new Game();
        g.setId(rs.getInt("id"));
        g.setTitle(rs.getString("title"));
        g.setGenre(rs.getString("genre"));
        g.setPrice(rs.getDouble("price"));
        g.setDiscount(rs.getDouble("discount"));
        g.setStock(rs.getInt("stock"));
        g.setReleaseDate(parseReleaseDate(rs.getString("release_date")));
        g.setImageUrl(rs.getString("image_url"));
        g.setTrailerUrl(rs.getString("trailer_url"));
        g.setDescription(rs.getString("description"));
        g.setPublished(rs.getBoolean("published"));
        return g;
    }

    private String formatReleaseDate(LocalDate releaseDate) {
        return releaseDate != null ? releaseDate.toString() : null;
    }

    private LocalDate parseReleaseDate(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) return null;

        String value = rawValue.trim();
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            // Older rows may contain epoch milliseconds instead of yyyy-MM-dd.
        }

        try {
            long epochMillis = Long.parseLong(value);
            return Instant.ofEpochMilli(epochMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        } catch (NumberFormatException ignored) {
            throw new DatabaseException("Invalid release date value in games table: " + value);
        }
    }
}
