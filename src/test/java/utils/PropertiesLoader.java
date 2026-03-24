package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PropertiesLoader {

    private static final Logger logger = LoggerFactory.getLogger(PropertiesLoader.class);
    private static final Properties properties = new Properties();
    private static final String PROPERTIES_FILE = "api.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = PropertiesLoader.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                logger.warn("Properties file {} not found in classpath", PROPERTIES_FILE);
                return;
            }
            properties.load(input);
            logger.info("Loaded {} properties from {}", properties.size(), PROPERTIES_FILE);
        } catch (IOException e) {
            logger.error("Error loading properties file {}: {}", PROPERTIES_FILE, e.getMessage());
        }
    }

    public static String getPropertyWithEnvironmentOverride(String key, String envVarName) {
        String envValue = System.getenv(envVarName);
        if (envValue != null && !envValue.isBlank()) {
            logger.info("Using environment override for key {}", key);
            return envValue;
        }
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for key {}: {}", key, value);
            }
        }
        return defaultValue;
    }
}
