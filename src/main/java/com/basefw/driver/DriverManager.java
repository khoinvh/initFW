package com.basefw.driver;

import com.basefw.utils.BaseLog;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per thread, so tests can run in parallel without sharing a browser.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserType> BROWSER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start(BrowserType browser) {
        if (DRIVER.get() != null) {
            quit();
        }
        DRIVER.set(DriverFactory.create(browser));
        BROWSER.set(browser);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver for thread " + Thread.currentThread().getName()
                    + ". Does the test class extend BaseTest?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static BrowserType getBrowser() {
        return BROWSER.get();
    }

    /** Quits the browser; never throws, so a broken session cannot fail the next test. */
    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (Exception e) {
            BaseLog.warn("Could not quit WebDriver: " + e.getMessage());
        } finally {
            DRIVER.remove();
            BROWSER.remove();
        }
    }
}
