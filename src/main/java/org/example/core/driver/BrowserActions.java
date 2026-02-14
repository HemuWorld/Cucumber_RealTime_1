package org.example.core.driver;

import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BrowserActions {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BrowserActions() {
        this.driver = DriverManager.getDriver();

        int waitTime = ConfigManager.getInstance()
                .getInt(ConfigKey.EXPLICIT_WAIT);

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(waitTime));
    }

    // =========================
    // Navigation
    // =========================

    public void navigateTo(String url, boolean isExtraWork) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL cannot be null or empty.");
        }
        if (!isExtraWork) {
            driver.get(url);
        } else {
            driver.get(url);
            driver.manage().window().maximize();
        }
    }

    // =========================
    // Element Actions
    // =========================

    public void click(By locator) {
        WebElement element = wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        );
        element.click();
    }

    public void type(By locator, String text) {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );
        element.clear();
        element.sendKeys(text);
    }

    public boolean isElementDisplayed(By locator) {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(locator)
            ).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getPageSource() {
        return driver.getPageSource();
    }
}
