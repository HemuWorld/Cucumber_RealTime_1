package org.example.core.services;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import org.example.core.reporting.ExtentContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class ReportingService {

    private static final Logger log =
            LoggerFactory.getLogger(ReportingService.class);

    private ReportingService() {
    }

    public static void attachFailure(
            FailureContext context,
            Optional<String> screenshotPath
    ) {

        try {

            ExtentTest stepNode = ExtentContext.getStep();
            ExtentTest scenarioNode = ExtentContext.getScenario();

            ExtentTest node = stepNode != null ? stepNode : scenarioNode;

            if (node == null) {
                log.warn("No Extent node found. Failure not reported.");
                return;
            }

            if (screenshotPath.isPresent()) {

                node.fail(
                        context.throwable(),
                        MediaEntityBuilder
                                .createScreenCaptureFromPath(
                                        screenshotPath.get()
                                )
                                .build()
                );

            } else {
                node.fail(context.throwable());
            }

        } catch (Exception e) {
            log.error("Failed to attach failure to Extent", e);
        }
    }
}
