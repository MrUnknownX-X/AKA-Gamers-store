package com.gamestore.util;

import com.gamestore.exception.DatabaseException;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class DBConnection {

    // SQLite configuration
    private static final String CONNECTION_URL = "jdbc:sqlite:gamestore.db";

    private static Connection connection;
    private static boolean initialized = false;

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(CONNECTION_URL);
                if (!initialized) {
                    initSchema(connection);
                    seedAdmin(connection);
                    initialized = true;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to SQLite database: " + e.getMessage(), e);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to close database connection: " + e.getMessage(), e);
        }
    }

    public static void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }

    public static void commitTransaction() throws SQLException {
        Connection conn = getConnection();
        conn.commit();
        conn.setAutoCommit(true);
    }

    public static void rollbackTransaction() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Failed to rollback transaction: " + e.getMessage());
        }
    }

    private static void initSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        username TEXT,
                        email TEXT NOT NULL UNIQUE,
                        password TEXT NOT NULL,
                        address TEXT,
                        phone TEXT,
                        role TEXT NOT NULL DEFAULT 'CUSTOMER',
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS games (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        genre TEXT,
                        price REAL NOT NULL DEFAULT 0,
                        discount REAL NOT NULL DEFAULT 0,
                        stock INTEGER NOT NULL DEFAULT 0,
                        release_date DATE,
                        image_url TEXT,
                        trailer_url TEXT,
                        description TEXT,
                        published BOOLEAN NOT NULL DEFAULT FALSE
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS carts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_id INTEGER NOT NULL
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS cart_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        cart_id INTEGER NOT NULL,
                        game_id INTEGER NOT NULL,
                        quantity INTEGER NOT NULL DEFAULT 1
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_id INTEGER NOT NULL,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS order_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        order_id INTEGER NOT NULL,
                        game_id INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        price_at_purchase REAL NOT NULL
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        game_id INTEGER NOT NULL,
                        customer_id INTEGER NOT NULL,
                        rating INTEGER NOT NULL,
                        comment TEXT,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS otp_tokens (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        token TEXT NOT NULL,
                        expires_at DATETIME NOT NULL,
                        used BOOLEAN NOT NULL DEFAULT FALSE
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS user_settings (
                        user_id INTEGER PRIMARY KEY,
                        theme TEXT DEFAULT 'DARK',
                        notifications_enabled BOOLEAN DEFAULT TRUE,
                        compact_view BOOLEAN DEFAULT FALSE,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS advertisements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        image_url TEXT,
                        link_url TEXT,
                        active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )""");

            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_games_published ON games(published)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_games_genre ON games(genre)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders(customer_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_reviews_game_id ON reviews(game_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_cart_items_cart_id ON cart_items(cart_id)");
        }
        runMigrations(conn);
    }

    private static void runMigrations(Connection conn) {
        String[] columns = {"username", "address", "phone"};
        for (String col : columns) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE users ADD COLUMN " + col + " TEXT");
            } catch (SQLException e) {
                if (!e.getMessage().contains("duplicate column name")) {
                    System.err.println("Migration Error: " + e.getMessage());
                }
            }
        }
    }

    private static void seedAdmin(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String hash = BCrypt.hashpw("admin123", BCrypt.gensalt());
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, "Admin");
                    ps.setString(2, "admin@gamestore.com");
                    ps.setString(3, hash);
                    ps.setString(4, "MANAGER");
                    ps.executeUpdate();
                }
            }
        }
    }
}
