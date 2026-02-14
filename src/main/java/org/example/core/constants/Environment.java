package org.example.core.constants;

public enum Environment {

    DEV,
    QA,
    STAGE,
    PROD;


    public static Environment from(String value) {
        try {
            return Environment.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid environment: " + value +
                            ". Allowed values: DEV, QA, STAGE, PROD"
            );
        }
    }

    public String fileSuffix() {
        return name().toLowerCase();
    }
}
