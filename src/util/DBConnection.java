package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to the MySQL database using settings from db.properties.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static File resolveConfigFile() {
        String[] candidates = {
                CONFIG_FILE,
                "../" + CONFIG_FILE,
                "../../" + CONFIG_FILE
        };
        for (String path : candidates) {
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                return file;
            }
        }
        return new File(CONFIG_FILE);
    }

    /**
     * Reads db.properties and returns an active MySQL Connection.
     */
    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        File configFile = resolveConfigFile();

        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException(
                    "Could not read '" + CONFIG_FILE + "'. Copy db.properties.example to db.properties and set your MySQL credentials.",
                    e
            );
        }

        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        if (url == null || url.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null) {
            throw new SQLException("Database properties (db.url, db.username, db.password) are incomplete in " + CONFIG_FILE);
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found. Make sure mysql-connector-j JAR in lib/ is on the classpath.",
                    e
            );
        }

        return DriverManager.getConnection(url.trim(), username.trim(), password);
    }

    /**
     * Verifies database connectivity and prints a clear status message.
     */
    public static boolean testConnection() {
        System.out.println("Connecting to MySQL...");

        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Database Connected Successfully!");
                System.out.println("Database: " + conn.getCatalog());
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            System.out.println("Reason: " + e.getMessage());
        }

        return false;
    }

    /**
     * Simple standalone entry point to test the JDBC connection in Phase 3.
     */
    public static void main(String[] args) {
        testConnection();
    }
}
