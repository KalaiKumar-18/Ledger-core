package com.ledgercore.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties props = new Properties();
    private static String activeUrl;

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find db.properties in src/main/resources");
            }
            props.load(input);
            activeUrl = props.getProperty("db.url");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    // Called by JUnit tests so tests run on ledger_core_test instead of your main database
    public static void useTestDatabase() {
        String testUrl = props.getProperty("db.test.url");
        if (testUrl == null || testUrl.isBlank()) {
            throw new RuntimeException("db.test.url is missing in db.properties");
        }
        activeUrl = testUrl;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                activeUrl,
                props.getProperty("db.username"),
                props.getProperty("db.password")
        );
    }
}
