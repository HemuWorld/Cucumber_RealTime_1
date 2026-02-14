package org.example.core.config;

import org.example.core.constants.FrameworkConstants;

/**
 * ConfigKey
 * Strongly-typed representation of configuration keys
 * Each key optionally carries a framework default value
 * Purpose:
 * - Eliminates magic strings across the framework
 * - Provides compile-time safety
 * - Centralizes all configuration keys in one place
 * - Improves refactoring and maintainability
 * This enum works together with ConfigManager
 * to provide type-safe configuration access.
 * Example usage:
 * configManager.get(ConfigKey.BASE_URL);
 * Instead of:
 * configManager.get("base.url");
 */
public enum ConfigKey {

    // ===============================
    // Environment
    // ===============================
    ENV("env", FrameworkConstants.DEFAULT_ENV),

    // ===============================
    // Application
    // ===============================
    BASE_URL("base.url", null), // Required

    // ===============================
    // Execution
    // ===============================
    BROWSER("browser", FrameworkConstants.DEFAULT_BROWSER),
    EXECUTION_MODE("execution.mode", FrameworkConstants.DEFAULT_EXECUTION_MODE),

    // ===============================
    // Waits
    // ===============================
    IMPLICIT_WAIT("implicit.wait", String.valueOf(FrameworkConstants.DEFAULT_IMPLICIT_WAIT)),
    EXPLICIT_WAIT("explicit.wait", String.valueOf(FrameworkConstants.DEFAULT_EXPLICIT_WAIT)),

    // ===============================
    // Directories
    // ===============================
    SCREENSHOT_DIR("screenshot.dir", FrameworkConstants.DEFAULT_SCREENSHOT_DIR),
    REPORT_DIR("report.dir", FrameworkConstants.DEFAULT_REPORT_DIR),

    // ===============================
    // Naming Strategies
    // ===============================
    SCREENSHOT_NAMING_STRATEGY("screenshot.naming.strategy", FrameworkConstants.DEFAULT_SCREENSHOT_NAMING_STRATEGY),

    RETRY_COUNT("retry.count", FrameworkConstants.DEFAULT_RETRY_COUNT),

    SCREENSHOT_FORMAT("screenshot.format", FrameworkConstants.DEFAULT_SCREENSHOT_FORMAT);


    private final String key;
    private final String defaultValue;

    ConfigKey(String key, String defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
    }

    public String key() {
        return key;
    }

    public String defaultValue() {
        return defaultValue;
    }

    public boolean isRequired() {
        return defaultValue == null;
    }

    @Override
    public String toString() {
        return key;
    }
}