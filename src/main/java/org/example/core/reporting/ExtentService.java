package org.example.core.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;
import org.example.core.execution.ExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentService {

    private static final Logger log =
            LoggerFactory.getLogger(ExtentService.class);

    // 🔥 Must be volatile for double-checked locking
    private static volatile ExtentReports extent;

    private ExtentService() {
    }

    /* ======================================================
       THREAD-SAFE LAZY INITIALIZATION
    ====================================================== */

    public static ExtentReports getInstance() {

        if (extent == null) {   // First check (no locking)

            synchronized (ExtentService.class) {

                if (extent == null) {   // Second check (with locking)
                    extent = initializeExtent();
                }
            }
        }

        return extent;
    }

    /* ======================================================
       INITIALIZATION LOGIC
    ====================================================== */

    private static ExtentReports initializeExtent() {

        try {
            Files.createDirectories(ExecutionContext.getReportsDir());

            Path reportFile = ExecutionContext
                    .getReportsDir()
                    .resolve("index.html");

            log.info("Initializing Extent Report at: {}",
                    reportFile.toAbsolutePath());

            ExtentSparkReporter spark =
                    new ExtentSparkReporter(reportFile.toString());

            spark.config().setTimelineEnabled(true);
            spark.config().setDocumentTitle("Automation Execution Report");
            spark.config().setReportName("Functional Test Results");

            ExtentReports reports = new ExtentReports();
            reports.attachReporter(spark);

            reports.setSystemInfo("Environment",
                    ConfigManager.getInstance().get(ConfigKey.ENV));

            reports.setSystemInfo("Browser",
                    ConfigManager.getInstance().get(ConfigKey.BROWSER));

            reports.setSystemInfo("Execution Mode",
                    ConfigManager.getInstance().get(ConfigKey.EXECUTION_MODE));

            return reports;

        } catch (Exception e) {
            log.error("Failed to initialize Extent Report", e);
            throw new RuntimeException(e);
        }
    }

    /* ======================================================
       SAFE FLUSH
    ====================================================== */

    public static void flush() {

        if (extent != null) {
            synchronized (ExtentService.class) {
                log.info("Flushing Extent Report...");
                extent.flush();
                log.info("Extent Report flushed successfully.");
            }
        }
    }
}
