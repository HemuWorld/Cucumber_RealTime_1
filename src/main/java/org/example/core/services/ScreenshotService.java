package org.example.core.services;

import org.example.core.utils.ScreenshotUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class ScreenshotService {

    private static final Logger log =
            LoggerFactory.getLogger(ScreenshotService.class);

    private ScreenshotService() {
    }

    public static Optional<String> capture(String name) {

        try {
            return ScreenshotUtil.capture(name);
        } catch (Exception e) {
            log.error("Screenshot capture failed", e);
            return Optional.empty();
        }
    }
}
