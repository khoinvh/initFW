package com.basefw.driver;

import com.basefw.config.Configuration;
import com.basefw.utils.BaseLog;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/** Creates a configured WebDriver, locally or on a Selenium Grid when remote.url is set. */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(BrowserType browser) {
        String remoteUrl = Configuration.remoteUrl();
        WebDriver driver;
        if (remoteUrl != null) {
            BaseLog.info(String.format("Starting %s on Selenium Grid %s", browser, remoteUrl));
            try {
                RemoteWebDriver remote = new RemoteWebDriver(URI.create(remoteUrl).toURL(), browser.options());
                // send local files to the node when a test uploads one (otherwise the path does not exist there)
                remote.setFileDetector(new LocalFileDetector());
                driver = remote;
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid remote.url: " + remoteUrl, e);
            }
        } else {
            BaseLog.info(String.format("Starting local %s%s", browser, Configuration.headless() ? " (headless)" : ""));
            driver = browser.createLocal();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Configuration.pageLoadSeconds()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        driver.manage().deleteAllCookies();
        return driver;
    }
}
