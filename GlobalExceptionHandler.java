package org.iwsim21_19.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GlobalExceptionHandler implements Thread.UncaughtExceptionHandler {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public void uncaughtException(Thread thread, Throwable exception) {
        logError(exception);
        showGenericError();
    }

    private void logError(Throwable exception) {
        LOGGER.error("Uncaught exception", exception);
    }

    private void showGenericError() {
        System.out.println("Something went wrong. Please try again later.");
    }
}
