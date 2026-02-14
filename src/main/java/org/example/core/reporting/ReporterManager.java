package org.example.core.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

public final class ReporterManager {

    private ReporterManager() {
    }

    private static ExtentReports extent() {
        return ExtentService.getInstance();
    }

    public static void createFeature(String featureName) {
        ExtentTest feature = extent().createTest(featureName);
        ExtentContext.setFeature(feature);
    }

    public static void createScenario(String scenarioName) {

        ExtentTest parent = ExtentContext.getFeature();

        ExtentTest scenario =
                parent != null
                        ? parent.createNode(scenarioName)
                        : extent().createTest(scenarioName);

        ExtentContext.setScenario(scenario);

    }

    public static void createStep(String stepName) {

        ExtentTest parent = ExtentContext.getScenario();

        ExtentTest step =
                parent != null
                        ? parent.createNode(stepName)
                        : extent().createTest(stepName);

        ExtentContext.setStep(step);

    }

    public static ExtentTest getScenario() {
        return ExtentContext.getScenario();
    }

    public static void flush() {
        ExtentService.flush();
    }


    public static void clearContext() {
        ExtentContext.clear();
    }
}
