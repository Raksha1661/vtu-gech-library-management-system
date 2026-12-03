package com.vtu.gech.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Dedicated JDBC MySQL Connectivity Manager for the VTU GECH Library System.
 * Reads configuration from application.properties (or environment variables)
 * and establishes connections to the `vtu_gech_library` MySQL database.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/vtu_gech_library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String DB_URL;
    private static final String DB_USER;
    private static final String DB_PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[DBConnection] Warning: Could not load application.properties, using defaults: " + e.getMessage());
        }

        String driver = props.getProperty("db.driver", DEFAULT_DRIVER);
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found on classpath: " + driver, e);
        }

        DB_URL = System.getenv().getOrDefault("VTU_DB_URL", props.getProperty("db.url", DEFAULT_URL));
        DB_USER = System.getenv().getOrDefault("VTU_DB_USER", props.getProperty("db.username", DEFAULT_USER));
        DB_PASSWORD = System.getenv().getOrDefault("VTU_DB_PASSWORD", props.getProperty("db.password", DEFAULT_PASSWORD));
    }

    private DBConnection() {
        // Utility class
    }

    /**
     * Opens and returns a fresh JDBC Connection to the MySQL database.
     *
     * @return active MySQL Connection
     * @throws SQLException if database connectivity fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Checks whether the MySQL database is reachable.
     *
     * @return true if a valid connection can be opened, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(3);
        } catch (SQLException e) {
            System.err.println("[DBConnection] Connection check failed: " + e.getMessage());
            return false;
        }
    }
}
