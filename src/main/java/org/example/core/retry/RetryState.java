package org.example.core.retry;

public final class RetryState {

    private static final ThreadLocal<RetryInfo> STATE =
            ThreadLocal.withInitial(RetryInfo::new);

    private RetryState() {
    }

    public static void initialize(int maxRetry) {
        STATE.set(new RetryInfo(maxRetry));
    }

    public static void increment() {
        STATE.get().attempt++;
    }

    public static int getAttempt() {
        return STATE.get().attempt;
    }

    public static int getMaxRetry() {
        return STATE.get().maxRetry;
    }

    public static boolean isFinalAttempt() {
        return getAttempt() >= getMaxRetry();
    }

    public static void reset() {
        STATE.remove();
    }

    private static class RetryInfo {
        final int maxRetry;
        int attempt = 1;

        RetryInfo() {
            this.maxRetry = 1;
        }

        RetryInfo(int maxRetry) {
            this.maxRetry = maxRetry;
        }
    }
}
