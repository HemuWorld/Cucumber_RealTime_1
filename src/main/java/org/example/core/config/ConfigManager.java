package org.example.core.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.core.constants.Environment;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Slf4j
public final class ConfigManager {

    private static final ConfigManager INSTANCE = new ConfigManager();


    @Getter
    private final Environment environment;

    private final Properties properties = new Properties();


    private ConfigManager() {
        this.environment = resolveEnvironment();
        loadEnvironmentProperties();
        validateRequiredKeys();
    }

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    // ==========================================================
    // Environment Resolution (Immutable + Validated)
    // ==========================================================

    private Environment resolveEnvironment() {

        String envValue = System.getProperty(
                ConfigKey.ENV.key(),
                ConfigKey.ENV.defaultValue()
        );

        Environment env = Environment.from(envValue);

        log.info("Resolved Environment: {}", env);

        return env;
    }

    // ==========================================================
    // Load Environment-Based Config
    // ==========================================================

    private void loadEnvironmentProperties() {

        String fileName = "config/config-" +
                environment.fileSuffix() + ".properties";

        try (InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream(fileName)) {

            if (is == null) {
                throw new IllegalStateException(
                        fileName + " not found in classpath."
                );
            }

            properties.load(is);

            log.info("******** RUNNING TESTS ON {} ENVIRONMENT ********", environment.name());

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load " + fileName, e
            );
        }
    }

    private void validateRequiredKeys() {
        for (ConfigKey key : ConfigKey.values()) {
            if (key.isRequired()) {
                if (resolveValue(key) == null) {
                    throw new IllegalStateException(
                            "Missing required config key: " + key
                    );
                }
            }
        }
    }

    // ==========================================================
    // Public API
    // ==========================================================

    public String get(ConfigKey key) {

        String value = resolveValue(key);

        if (value == null) {
            log.error("Missing required config key: {}", key);
            throw new IllegalStateException("Missing required config key: " + key);
        }

        logIfNotSensitive(key);
        return value;
    }

    public int getInt(ConfigKey key) {
        return Integer.parseInt(get(key));
    }

    public long getLong(ConfigKey key) {
        return Long.parseLong(get(key));
    }

    public boolean getBoolean(ConfigKey key) {
        return Boolean.parseBoolean(get(key));
    }

    // ==========================================================
    // Resolution Logic
    // ==========================================================

    private String resolveValue(ConfigKey key) {

        // 1️⃣ System Property Override
        String systemValue = System.getProperty(key.key());
        if (systemValue != null) {
            log.debug("Using system override for: {}", key);
            return systemValue;
        }

        // 2️⃣ Environment File
        String fileValue = properties.getProperty(key.key());
        if (fileValue != null) {
            return fileValue;
        }

        // 3️⃣ Default from Enum
        if (!key.isRequired()) {
            log.warn("Using default value for key: {}", key);
            return key.defaultValue();
        }

        return null;
    }

    // ==========================================================
    // Logging Helpers
    // ==========================================================

    private void logIfNotSensitive(ConfigKey key) {
        if (!isSensitive(key.key())) {
            log.debug("Resolved config key: {}", key);
        }
    }

    private boolean isSensitive(String key) {
        String lower = key.toLowerCase();
        return lower.contains("password")
                || lower.contains("secret")
                || lower.contains("token");
    }
}
