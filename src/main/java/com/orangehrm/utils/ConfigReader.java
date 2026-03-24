package com.orangehrm.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Reads configuration from config.properties file.
 * Provides centralized access to all test configuration parameters.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    static {
        loadProperties();
    }

    private ConfigReader() {
        // Utility class - prevent instantiation
    }

    private static void loadProperties() {
        try (InputStream inputStream = new FileInputStream(CONFIG_FILE)) {
            properties.load(inputStream);
            log.info("Configuration loaded successfully from: {}", CONFIG_FILE);
        } catch (IOException e) {
            log.error("Failed to load configuration file: {}", CONFIG_FILE, e);
            throw new RuntimeException("Could not load config.properties: " + e.getMessage(), e);
        }
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isEmpty()) {
            log.warn("Property '{}' not found or empty in config.properties", key);
        }
        return value;
    }

    public static String getAppUrl() {
        return getProperty("app.url");
    }

    public static String getValidUsername() {
        return getProperty("app.valid.username");
    }

    public static String getValidPassword() {
        return getProperty("app.valid.password");
    }

    public static String getInvalidUsername() {
        return getProperty("app.invalid.username");
    }

    public static String getInvalidPassword() {
        return getProperty("app.invalid.password");
    }

    public static String getBrowser() {
        return getProperty("browser");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless"));
    }

    public static int getImplicitWait() {
        return Integer.parseInt(getProperty("implicit.wait"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(getProperty("explicit.wait"));
    }

    public static int getPageLoadTimeout() {
        return Integer.parseInt(getProperty("page.load.timeout"));
    }

    public static String getExtentReportPath() {
        return getProperty("extent.report.path");
    }

    public static String getPdfReportPath() {
        return getProperty("pdf.report.path");
    }

    public static String getScreenshotsDir() {
        return getProperty("screenshots.dir");
    }
}
