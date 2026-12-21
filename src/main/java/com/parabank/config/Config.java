package com.parabank.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Single source of configuration for the framework and the tests.
 *
 * <p>Values are read from {@code config.properties} on the classpath and can be
 * overridden, in order of precedence, by a JVM system property of the same name
 * ({@code -Dheadless=false}) or by an upper-case environment variable
 * ({@code HEADLESS=false}, {@code BASE_URL=...}).
 */
public final class Config {

    private static final String FILE_NAME = "config.properties";
    private static final Properties PROPERTIES = load();

    private Config() {
    }

    public static String get(String key) {
        String override = override(key);
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing configuration value for key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    private static String override(String key) {
        String fromSystemProperty = System.getProperty(key);
        if (fromSystemProperty != null && !fromSystemProperty.isBlank()) {
            return fromSystemProperty;
        }
        String environmentKey = key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
        return System.getenv(environmentKey);
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = Config.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (stream == null) {
                throw new IllegalStateException(FILE_NAME + " was not found on the classpath");
            }
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + FILE_NAME, e);
        }
        return properties;
    }
}
