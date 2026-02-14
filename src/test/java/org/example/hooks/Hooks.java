package org.example.hooks;

import io.cucumber.java.*;
import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;
import org.example.core.driver.BrowserActions;
import org.example.core.driver.DriverManager;
import org.example.core.execution.ExecutionContext;
import org.example.core.reporting.ExtentContext;
import org.example.core.reporting.ExtentService;
import org.example.core.reporting.ReporterManager;
import org.example.core.retry.RetryState;
import org.example.core.services.FailureContext;
import org.example.core.services.FailureHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.UUID;

public class Hooks {

    private static final Logger log =
            LoggerFactory.getLogger(Hooks.class);

    @BeforeAll
    public static void beforeAll() {
        ExecutionContext.initialize();
        ExtentService.getInstance();
    }


    @AfterAll
    public static void afterAll() {
        ReporterManager.flush();
        log.info("===== EXECUTION FINISHED =====");
    }


    /* ======================================================
       SCENARIO LEVEL
    ====================================================== */

    @Before
    public void beforeScenario(Scenario scenario) {

        // 🔥 MDC for traceability (Enterprise Standard)
        MDC.put("testId", UUID.randomUUID().toString());
        MDC.put("scenarioName", scenario.getName());

        log.info("===== STARTING SCENARIO: {} =====", scenario.getName());

        // Feature handling
        String featureName = scenario.getUri().getPath();
        featureName = featureName.substring(featureName.lastIndexOf("/") + 1);

        if (ExtentContext.getFeature() == null) {
            ReporterManager.createFeature(featureName);
        }

        RetryState.reset();

        ReporterManager.createScenario(scenario.getName());

        scenario.getSourceTagNames()
                .stream()
                .map(tag -> tag.replace("@", ""))
                .forEach(tag ->
                        ReporterManager.getScenario().assignCategory(tag)
                );

        // Driver Init
        DriverManager.initDriver();

        String baseUrl = ConfigManager.getInstance().get(ConfigKey.BASE_URL);
        new BrowserActions().navigateTo(baseUrl, true);
    }


    /* ======================================================
       SCENARIO CLEANUP
    ====================================================== */

    @After
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            FailureHandler.handle(
                    new FailureContext(
                            "Scenario Failed: " + scenario.getName(),
                            null
                    )
            );
        }

        DriverManager.quitDriver();
        ReporterManager.clearContext();
    }


}
