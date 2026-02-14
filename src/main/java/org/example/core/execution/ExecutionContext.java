package org.example.core.execution;

import lombok.Getter;
import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ExecutionContext {

    @Getter
    private static Path runRoot;

    @Getter
    private static Path reportsDir;

    @Getter
    private static Path screenshotsDir;

    private ExecutionContext() {
    }

    public static synchronized void initialize() {

        if (runRoot != null) {
            return;
        }

        try {

            String env = ConfigManager.getInstance()
                    .get(ConfigKey.ENV);

            LocalDateTime now = LocalDateTime.now();

            String year = now.format(DateTimeFormatter.ofPattern("yyyy"));
            String month = now.format(DateTimeFormatter.ofPattern("MM"));
            String day = now.format(DateTimeFormatter.ofPattern("dd"));
            String time = now.format(DateTimeFormatter.ofPattern("HH_mm_ss"));

            runRoot = Path.of(
                    "Reports",
                    env,
                    year,
                    month,
                    day,
                    time
            );

            reportsDir = runRoot.resolve("Reports");
            screenshotsDir = runRoot.resolve("Screenshots");

            Files.createDirectories(reportsDir);
            Files.createDirectories(screenshotsDir);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to initialize execution folders", e
            );
        }
    }
}
