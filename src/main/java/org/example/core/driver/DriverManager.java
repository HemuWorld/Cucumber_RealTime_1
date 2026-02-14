package org.example.core.driver;

import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;
import org.example.core.constants.ExecutionMode;
import org.openqa.selenium.WebDriver;

public final class DriverManager {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverManager() {
    }

    // 🔥 Add this back
    public static WebDriver getInternalDriver() {
        return driver.get();
    }

    public static void initDriver() {
        if (driver.get() != null) return;

        String browser = ConfigManager.getInstance().get(ConfigKey.BROWSER);
        String executionMode = ConfigManager.getInstance().get(ConfigKey.EXECUTION_MODE);

        ExecutionMode mode = ExecutionMode.valueOf(executionMode.toUpperCase());

        WebDriver createdDriver = DriverFactory.create(browser, mode);
        driver.set(createdDriver);
    }

    public static WebDriver getDriver() {
        WebDriver currentDriver = driver.get();

        if (currentDriver == null) {
            throw new IllegalStateException(
                    "Driver is not initialized. Call initDriver() first."
            );
        }

        return currentDriver;
    }

    public static void quitDriver() {
        WebDriver currentDriver = driver.get();

        if (currentDriver != null) {
            currentDriver.quit();
            driver.remove();
        }
    }
}

