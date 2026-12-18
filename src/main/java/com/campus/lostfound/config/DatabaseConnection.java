package com.campus.lostfound.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connectivity via JDBC for the Campus Lost & Found system.
 * Loads credentials from 'db.properties' to prevent hardcoded credentials.
 */
public class DatabaseConnection {

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static boolean initialized = false;
    private static String initializationError = null;

    static {
        loadProperties();
    }

    /**
     * Loads database credentials from db.properties file.
     * Looks first on the classpath, then in the local directory/resources.
     */
    private static synchronized void loadProperties() {
        Properties props = new Properties();
        InputStream is = null;

        try {
            // 1. Try to load from classpath
            is = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties");

            // 2. Fallback to file system paths if not found in classpath
            if (is == null) {
                File file = new File("src/main/resources/db.properties");
                if (file.exists()) {
                    is = new FileInputStream(file);
                } else {
                    File rootFile = new File("db.properties");
                    if (rootFile.exists()) {
                        is = new FileInputStream(rootFile);
                    }
                }
            }

            if (is != null) {
                props.load(is);
                dbUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
                dbUser = props.getProperty("db.user", "root");
                dbPassword = props.getProperty("db.password", "root");
                initialized = true;
            } else {
                // If db.properties doesn't exist, fall back to default development settings
                dbUrl = "jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                dbUser = "root";
                dbPassword = "root";
                initialized = true;
            }

            // Register MySQL Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            initializationError = "MySQL JDBC Driver (com.mysql.cj.jdbc.Driver) not found in classpath. " +
                    "Please ensure mysql-connector-j dependency is installed.";
        } catch (Exception e) {
            initializationError = "Failed to load database properties: " + e.getMessage();
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * Obtains a fresh JDBC Connection to the MySQL database.
     *
     * @return a valid java.sql.Connection
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized || initializationError != null) {
            loadProperties();
            if (initializationError != null) {
                throw new SQLException(initializationError);
            }
        }

        try {
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (SQLException e) {
            String friendlyMessage = buildFriendlyErrorMessage(e);
            throw new SQLException(friendlyMessage, e.getSQLState(), e.getErrorCode(), e);
        }
    }

    /**
     * Tests whether the database connection is currently operational.
     *
     * @return true if connection succeeded, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Produces a clean, beginner-friendly diagnostic message for connection issues.
     */
    private static String buildFriendlyErrorMessage(SQLException e) {
        String msg = e.getMessage();
        if (msg == null) msg = "";

        if (msg.contains("Communications link failure") || msg.contains("Connection refused")) {
            return "Cannot connect to MySQL Server.\n\n" +
                   "Please verify that:\n" +
                   "1. MySQL Server is running (service 'MySQL80' in Windows Services).\n" +
                   "2. MySQL is listening on port 3306.\n" +
                   "3. Your network or local firewall allows local loopback connections.";
        } else if (msg.contains("Access denied for user")) {
            return "MySQL Authentication Failed.\n\n" +
                   "Access denied for user '" + dbUser + "'.\n" +
                   "Please update 'src/main/resources/db.properties' with the correct username and password.";
        } else if (msg.contains("Unknown database")) {
            return "Database 'campus_lost_found' does not exist.\n\n" +
                   "Please run the SQL initialization script 'database/schema.sql' in MySQL Workbench to create the database.";
        }
        return "Database Error: " + msg;
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    public static String getDbUser() {
        return dbUser;
    }
}

