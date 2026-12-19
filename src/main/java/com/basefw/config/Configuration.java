package com.basefw.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings from config.properties on the classpath.
 * Any key can be overridden on the command line, e.g. -Dbrowser=firefox -Dheadless=true,
 * or by an environment variable in upper case with dots as underscores (BASE_URL, REMOTE_URL).
 */
public final class Configuration {

    private static final String FILE = "config.properties";
    private static final Properties PROPS = load();

    private Configuration() {
    }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Configuration.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + FILE, e);
        }
        return p;
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (isBlank(value)) {
            value = PROPS.getProperty(key);
        }
        return isBlank(value) ? null : value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static boolean headless() {
        return getBoolean("headless", false);
    }

    /** Selenium Grid URL, e.g. http://localhost:4444. Empty means run locally. */
    public static String remoteUrl() {
        return get("remote.url");
    }

    public static int explicitWaitSeconds() {
        return getInt("timeout.explicit", 20);
    }

    public static int pageLoadSeconds() {
        return getInt("timeout.pageload", 60);
    }

    public static int retryCount() {
        return getInt("retry.count", 1);
    }

    public static String windowSize() {
        return get("window.size", "1920,1080");
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
