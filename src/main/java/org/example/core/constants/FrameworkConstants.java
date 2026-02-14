package org.example.core.constants;

public final class FrameworkConstants {

    // Default configuration values (fallbacks only)
    public static final String DEFAULT_ENV = "qa";
    public static final String DEFAULT_BROWSER = "chrome";
    public static final String DEFAULT_EXECUTION_MODE = "LOCAL";
    public static final int DEFAULT_IMPLICIT_WAIT = 5;
    public static final int DEFAULT_EXPLICIT_WAIT = 10;
    // ==========================================================
    // Screenshot Related Constants
    // ==========================================================
    public static final String DEFAULT_SCREENSHOT_DIR = "ReportsAndLoggers/Screenshots";
    public static final String DEFAULT_SCREENSHOT_FORMAT = "png";
    public static final String DEFAULT_SCREENSHOT_NAMING_STRATEGY = "default";
    // ==========================================================
    // Report Related Constants
    // ==========================================================
    public static final String DEFAULT_REPORT_DIR = "ReportsAndLoggers/Reports";
    // ==========================================================
    // Retry Mechanism Constants
    // ==========================================================
    public static final String DEFAULT_RETRY_COUNT = "2";


    private FrameworkConstants() {
        throw new UnsupportedOperationException("Cannot instantiate constants class");
    }


}
