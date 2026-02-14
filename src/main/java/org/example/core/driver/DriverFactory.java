package org.example.core.driver;

import org.example.core.constants.ExecutionMode;
import org.example.core.listener.BrowserEventListener;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;

import java.net.URI;
import java.net.URL;
import java.util.logging.Level;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(String browser, ExecutionMode mode) {

        return switch (mode) {

            case LOCAL -> createLocal(browser);

            case GRID -> createRemote(browser, "http://localhost:4444/wd/hub");

            case CLOUD -> createRemote(browser, "https://your-cloud-url");

        };
    }

    private static WebDriver createLocal(String browser) {

        WebDriver rawDriver = switch (browser.toLowerCase()) {

            case "firefox" -> new FirefoxDriver(new FirefoxOptions());

            case "edge" -> new EdgeDriver(new EdgeOptions());
            case "chrome" -> {

                ChromeOptions options = new ChromeOptions();

                LoggingPreferences logs = new LoggingPreferences();
                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.PERFORMANCE, Level.ALL);

                options.setCapability(
                        "goog:loggingPrefs",
                        logs
                );

                yield new ChromeDriver(options);
            }
            default -> new ChromeDriver(new ChromeOptions());
        };

        // 🔥 Decorate driver with listener
        return new EventFiringDecorator<>(new BrowserEventListener())
                .decorate(rawDriver);
    }


    private static WebDriver createRemote(String browser, String hubUrl) {

        try {

            URL url = URI.create(hubUrl).toURL();

            WebDriver rawDriver = switch (browser.toLowerCase()) {

                case "firefox" -> new RemoteWebDriver(url, new FirefoxOptions());

                case "edge" -> new RemoteWebDriver(url, new EdgeOptions());

                default -> new RemoteWebDriver(url, new ChromeOptions());
            };

            return new EventFiringDecorator<>(new BrowserEventListener())
                    .decorate(rawDriver);

        } catch (Exception e) {
            throw new RuntimeException("Failed to create remote driver", e);
        }
    }


}
