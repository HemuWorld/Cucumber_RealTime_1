package org.example.core.utils;

import org.example.core.driver.DriverManager;
import org.example.core.execution.ExecutionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public final class ScreenshotUtil {

    private static final Logger log =
            LoggerFactory.getLogger(ScreenshotUtil.class);

    private ScreenshotUtil() {
    }

    /**
     * Captures screenshot and returns relative web-safe path.
     */
    public static Optional<String> capture(String name) {

        try {

            var driver = DriverManager.getInternalDriver();

            if (driver == null) {
                log.warn("Driver not available. Screenshot skipped.");
                return Optional.empty();
            }

            Path screenshotDir = ExecutionContext.getScreenshotsDir();

            if (screenshotDir == null) {
                log.error("ExecutionContext not initialized. Screenshot skipped.");
                return Optional.empty();
            }

            // Ensure directory exists (safe guard)
            Files.createDirectories(screenshotDir);

            // Sanitize file name
            String safeName = name.replaceAll("[^a-zA-Z0-9-_]", "_");

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("HH_mm_ss_SSS"));

            Path destination = screenshotDir.resolve(
                    safeName + "_" + timestamp + ".png"
            );

            Path source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE)
                    .toPath();

            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

            log.info("Screenshot saved at: {}", destination.toAbsolutePath());

            // Convert to relative web-safe path
            Path reportsDir = ExecutionContext.getReportsDir();

            String relativeWebPath = reportsDir
                    .relativize(destination)
                    .toString()
                    .replace("\\", "/");

            return Optional.of(relativeWebPath);

        } catch (Exception e) {
            log.error("Screenshot capture failed", e);
            return Optional.empty();
        }
    }
}
