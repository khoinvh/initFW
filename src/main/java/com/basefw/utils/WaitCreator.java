package com.basefw.utils;

import com.basefw.config.Configuration;
import com.basefw.driver.DriverManager;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;

public final class WaitCreator {

    private WaitCreator() {
    }

    /** Wait with the default timeout (timeout.explicit), polling every 250 ms. */
    public static FluentWait<WebDriver> webDriverWaiter() {
        return webDriverWaiter(Duration.ofSeconds(Configuration.explicitWaitSeconds()));
    }

    public static FluentWait<WebDriver> webDriverWaiter(long timeoutInSecond) {
        return webDriverWaiter(Duration.ofSeconds(timeoutInSecond));
    }

    public static FluentWait<WebDriver> webDriverWaiter(Duration timeout) {
        return new FluentWait<>(DriverManager.getDriver())
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }
}
