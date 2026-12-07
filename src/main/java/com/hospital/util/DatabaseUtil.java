package com.hospital.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static String url;
    private static String username;
    private static String password;
    private static boolean initialized = false;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.err.println("Warning: db.properties not found, using defaults");
                setDefaults();
                return;
            }

            Properties props = new Properties();
            props.load(input);

            url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/hospital?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
            username = props.getProperty("db.username", "root");
            password = props.getProperty("db.password", "password");

            initialized = true;
        } catch (IOException e) {
            System.err.println("Error loading database properties: " + e.getMessage());
            setDefaults();
        }
    }

    private static void setDefaults() {
        url = "jdbc:mysql://localhost:3306/hospital?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        username = "root";
        password = "password";
        initialized = true;
    }

    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            loadProperties();
        }
        return DriverManager.getConnection(url, username, password);
    }

    public static void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                // Log but don't throw
                System.err.println("Error closing resource: " + e.getMessage());
            }
        }
    }

    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("Database connection successful!");
            System.out.println("Database: " + conn.getMetaData().getDatabaseProductName());
            System.out.println("Version: " + conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Make sure MySQL is running and db.properties is configured correctly.");
        }
    }
}