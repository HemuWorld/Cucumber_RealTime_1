package org.example.core.services;

import org.example.core.driver.DriverManager;
import org.example.core.retry.RetryState;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class FailureHandler {

    private static final Logger log =
            LoggerFactory.getLogger(FailureHandler.class);

    private FailureHandler() {
    }

    public static void handle(FailureContext context) {

        try {

            LogService.log(context);

            Optional<String> screenshot = Optional.empty();

            if (RetryState.isFinalAttempt()) {
                screenshot = ScreenshotService.capture(context.message());
            }

            ReportingService.attachFailure(context, screenshot);

            captureBrowserLogs();

        } catch (Exception e) {
            log.error("Failure handling crashed unexpectedly", e);
        }
    }

    private static void captureBrowserLogs() {
        try {
            WebDriver driver = DriverManager.getInternalDriver();

            if (driver != null) {
                LogEntries logs = driver.manage().logs().get(LogType.BROWSER);

                logs.forEach(entry ->
                        log.debug("BROWSER LOG: {}", entry.getMessage())
                );
            }

        } catch (Exception e) {
            log.warn("Unable to fetch browser logs", e);
        }
    }
}
