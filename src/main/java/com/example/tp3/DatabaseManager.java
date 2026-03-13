package com.example.tp3;

import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fournit une connexion JDBC vers une base SQLite locale et assure l'initialisation du schéma.
 */
public class DatabaseManager {

    private static final String DEFAULT_DB_NAME = "tickets.db";
    private static final String JDBC_PREFIX = "jdbc:sqlite:";

    private final String url;

    public DatabaseManager() {
        this(getDefaultDatabasePath());
    }

    public DatabaseManager(String dbPath) {
        this.url = JDBC_PREFIX + dbPath;
        initDatabase();
    }

    public static String getDefaultDatabasePath() {
        String userHome = System.getProperty("user.home");
        Path dir = Path.of(userHome, ".tp03-javafx");
        File folder = dir.toFile();
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return dir.resolve(DEFAULT_DB_NAME).toString();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void initDatabase() {
        // Crée la table si elle n'existe pas encore.
        try (Connection connection = getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS ticket (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "description TEXT, " +
                    "status TEXT NOT NULL, " +
                    "created_at TEXT NOT NULL" +
                    ")");
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'initialiser la base de données SQLite", e);
        }
    }
}
