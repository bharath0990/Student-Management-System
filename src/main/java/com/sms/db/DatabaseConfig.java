package com.sms.db;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads JDBC settings from config.properties on the classpath.
 */
public final class DatabaseConfig {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found on the classpath.");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load database configuration.", e);
        }
    }

    private DatabaseConfig() {
    }

    public static String getUrl() {
        String url = PROPERTIES.getProperty("db.url");
        return url != null ? url.trim() : null;
    }

    public static String getUser() {
        String user = PROPERTIES.getProperty("db.user");
        return user != null ? user.trim() : null;
    }

    public static String getPassword() {
        String password = PROPERTIES.getProperty("db.password");
        return password != null ? password.trim() : null;
    }
}
