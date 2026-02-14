package org.example.core.services;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class LogService {

    private static final Logger log =
            LoggerFactory.getLogger(LogService.class);

    private LogService() {
    }

    static void log(FailureContext context) {

        log.error(
                context.message(),
                context.throwable()
        );
    }

}
