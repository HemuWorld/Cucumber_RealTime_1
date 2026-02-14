package org.example.core.retry;

import org.example.core.config.ConfigKey;
import org.example.core.config.ConfigManager;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private final int maxRetryCount;

    public RetryAnalyzer() {
        int configured = ConfigManager.getInstance()
                .getInt(ConfigKey.RETRY_COUNT);

        this.maxRetryCount = Math.max(0, configured);
    }

    @Override
    public boolean retry(ITestResult result) {

        if (RetryState.getAttempt() == 1) {
            RetryState.initialize(maxRetryCount);
        }

        if (!RetryState.isFinalAttempt()) {

            RetryState.increment();
            return true;
        }

        return false;
    }
}
