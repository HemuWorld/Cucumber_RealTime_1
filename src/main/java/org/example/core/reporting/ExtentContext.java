package org.example.core.reporting;

import com.aventstack.extentreports.ExtentTest;

public final class ExtentContext {

    private static final ThreadLocal<ExtentTest> FEATURE = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> SCENARIO = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> STEP = new ThreadLocal<>();

    private ExtentContext() {
    }

    public static ExtentTest getFeature() {
        return FEATURE.get();
    }

    public static void setFeature(ExtentTest test) {
        FEATURE.set(test);
    }

    public static ExtentTest getScenario() {
        return SCENARIO.get();
    }

    public static void setScenario(ExtentTest test) {
        SCENARIO.set(test);
    }

    public static ExtentTest getStep() {
        return STEP.get();
    }

    public static void setStep(ExtentTest test) {
        STEP.set(test);
    }

    public static void clear() {
        FEATURE.remove();
        SCENARIO.remove();
        STEP.remove();
    }
}
