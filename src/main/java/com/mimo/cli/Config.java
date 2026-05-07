package com.mimo.cli;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration manager for MiMo CLI
 * 
 * Loads configuration from:
 * 1. Environment variables (highest priority)
 * 2. Configuration file
 * 3. Default values
 */
public class Config {
    private static final Logger logger = LoggerFactory.getLogger(Config.class);
    private static final Properties config = new Properties();
    
    // Default configuration values
    private static final String DEFAULT_API_URL = "https://api.mimo.ai/v1/chat/completions";
    private static final String DEFAULT_MODEL = "v2.5";
    private static final int DEFAULT_MAX_TOKENS = 500;
    private static final double DEFAULT_TEMPERATURE = 0.7;
    
    // Configuration file name
    private static final String CONFIG_FILE_NAME = "mimo-cli.properties";
    
    static {
        loadConfiguration();
    }
    
    /**
     * Load configuration from various sources
     */
    private static void loadConfiguration() {
        // 1. Load default values
        setDefaults();
        
        // 2. Load from configuration file
        loadFromFile();
        
        // 3. Override with environment variables
        loadFromEnvironment();
        
        logger.debug("Configuration loaded");
    }
    
    /**
     * Set default configuration values
     */
    private static void setDefaults() {
        config.setProperty("api.url", DEFAULT_API_URL);
        config.setProperty("model.default", DEFAULT_MODEL);
        config.setProperty("max.tokens.default", String.valueOf(DEFAULT_MAX_TOKENS));
        config.setProperty("temperature.default", String.valueOf(DEFAULT_TEMPERATURE));
        config.setProperty("timeout.seconds", "30");
        config.setProperty("retry.count", "3");
        config.setProperty("retry.delay.ms", "1000");
    }
    
    /**
     * Load configuration from file
     */
    private static void loadFromFile() {
        // Try to load from current directory
        File configFile = new File(CONFIG_FILE_NAME);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                config.load(fis);
                logger.info("Configuration loaded from file: {}", configFile.getAbsolutePath());
            } catch (IOException e) {
                logger.warn("Failed to load configuration file: {}", e.getMessage());
            }
        }
        
        // Try to load from user home directory
        String userHome = System.getProperty("user.home");
        File userConfigFile = new File(userHome, ".config/mimo-cli/" + CONFIG_FILE_NAME);
        if (userConfigFile.exists()) {
            try (FileInputStream fis = new FileInputStream(userConfigFile)) {
                config.load(fis);
                logger.info("Configuration loaded from user config: {}", userConfigFile.getAbsolutePath());
            } catch (IOException e) {
                logger.warn("Failed to load user configuration file: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Load configuration from environment variables
     */
    private static void loadFromEnvironment() {
        // API URL
        String apiUrl = System.getenv("MIMO_API_URL");
        if (apiUrl != null && !apiUrl.trim().isEmpty()) {
            config.setProperty("api.url", apiUrl.trim());
        }
        
        // API Key
        String apiKey = System.getenv("MIMO_API_KEY");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            config.setProperty("api.key", apiKey.trim());
        }
        
        // Default model
        String defaultModel = System.getenv("MIMO_DEFAULT_MODEL");
        if (defaultModel != null && !defaultModel.trim().isEmpty()) {
            config.setProperty("model.default", defaultModel.trim());
        }
        
        // Debug mode
        String debugMode = System.getenv("MIMO_DEBUG");
        if (debugMode != null && !debugMode.trim().isEmpty()) {
            config.setProperty("debug.mode", debugMode.trim());
        }
    }
    
    /**
     * Get API URL
     */
    public static String getApiUrl() {
        return config.getProperty("api.url", DEFAULT_API_URL);
    }
    
    /**
     * Get API Key
     */
    public static String getApiKey() {
        return config.getProperty("api.key", "");
    }
    
    /**
     * Get default model
     */
    public static String getDefaultModel() {
        return config.getProperty("model.default", DEFAULT_MODEL);
    }
    
    /**
     * Get default max tokens
     */
    public static int getDefaultMaxTokens() {
        try {
            return Integer.parseInt(config.getProperty("max.tokens.default", 
                    String.valueOf(DEFAULT_MAX_TOKENS)));
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_TOKENS;
        }
    }
    
    /**
     * Get default temperature
     */
    public static double getDefaultTemperature() {
        try {
            return Double.parseDouble(config.getProperty("temperature.default",
                    String.valueOf(DEFAULT_TEMPERATURE)));
        } catch (NumberFormatException e) {
            return DEFAULT_TEMPERATURE;
        }
    }
    
    /**
     * Get timeout in seconds
     */
    public static int getTimeoutSeconds() {
        try {
            return Integer.parseInt(config.getProperty("timeout.seconds", "30"));
        } catch (NumberFormatException e) {
            return 30;
        }
    }
    
    /**
     * Get retry count
     */
    public static int getRetryCount() {
        try {
            return Integer.parseInt(config.getProperty("retry.count", "3"));
        } catch (NumberFormatException e) {
            return 3;
        }
    }
    
    /**
     * Get retry delay in milliseconds
     */
    public static long getRetryDelayMs() {
        try {
            return Long.parseLong(config.getProperty("retry.delay.ms", "1000"));
        } catch (NumberFormatException e) {
            return 1000;
        }
    }
    
    /**
     * Check if debug mode is enabled
     */
    public static boolean isDebugMode() {
        String debugMode = config.getProperty("debug.mode", "false");
        return "true".equalsIgnoreCase(debugMode) || "1".equals(debugMode);
    }
    
    /**
     * Get all configuration as string for debugging
     */
    public static String getAllConfig() {
        StringBuilder sb = new StringBuilder();
        sb.append("MiMo CLI Configuration:\n");
        sb.append("=======================\n");
        
        for (String key : config.stringPropertyNames()) {
            // Mask API key for security
            if (key.contains("key") || key.contains("secret") || key.contains("password")) {
                String value = config.getProperty(key);
                String masked = value.length() > 4 ? 
                    "****" + value.substring(value.length() - 4) : "****";
                sb.append(String.format("%-25s: %s%n", key, masked));
            } else {
                sb.append(String.format("%-25s: %s%n", key, config.getProperty(key)));
            }
        }
        
        sb.append("=======================\n");
        return sb.toString();
    }
}