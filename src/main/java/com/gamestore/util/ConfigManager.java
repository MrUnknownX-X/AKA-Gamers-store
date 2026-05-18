package com.gamestore.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {
    private static final Properties properties = new Properties();

    static {
        // Try to load from .env or config.properties if they exist, 
        // but prioritize System Environment Variables
        try (FileInputStream in = new FileInputStream("config.properties")) {
            properties.load(in);
        } catch (IOException e) {
            // Fallback to environment variables only
        }
    }

    public static String get(String key) {
        // Prioritize Env Var
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        // Fallback to properties file
        return properties.getProperty(key);
    }

    public static String getSmtpEmail() {
        return get("SMTP_EMAIL");
    }

    public static String getSmtpPassword() {
        return get("SMTP_PASSWORD");
    }
}
