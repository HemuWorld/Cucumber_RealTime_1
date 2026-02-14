package org.example.core.listener;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class BrowserEventListener implements WebDriverListener {

    private static final Logger log =
            LoggerFactory.getLogger(BrowserEventListener.class);

    @Override
    public void beforeClick(WebElement element) {
        log.debug("Clicking element: {}", describe(element));
    }

    @Override
    public void afterClick(WebElement element) {
        log.debug("Clicked successfully");
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        log.debug("Typing into element: {}", describe(element));
    }

    @Override
    public void afterSendKeys(WebElement element, CharSequence... keysToSend) {
        log.debug("Typed successfully");
    }

    @Override
    public void onError(Object target,
                        Method method,
                        Object[] args,
                        InvocationTargetException e) {

        Throwable rootCause = e.getTargetException();

        log.error(
                "WebDriver error in method: {} | {}",
                method.getName(),
                rootCause.getMessage(),
                rootCause
        );
    }


    private String describe(WebElement element) {
        try {
            return element.toString();
        } catch (Exception e) {
            return "Unknown Element";
        }
    }

}
