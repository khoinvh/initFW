package com.basefw.driver;

import com.basefw.config.Configuration;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

/**
 * Supported browsers. Selenium Manager (built into Selenium 4.6+) downloads the matching driver,
 * so no WebDriverManager is needed.
 */
public enum BrowserType {

    CHROME {
        @Override
        public ChromeOptions options() {
            ChromeOptions o = new ChromeOptions();
            o.addArguments("--window-size=" + Configuration.windowSize(),
                    "--disable-notifications", "--disable-search-engine-choice-screen");
            if (Configuration.headless()) {
                o.addArguments("--headless=new");
            }
            if (Configuration.remoteUrl() != null || isLinuxCi()) {
                o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
            }
            return o;
        }

        @Override
        public WebDriver createLocal() {
            return new ChromeDriver(options());
        }
    },

    FIREFOX {
        @Override
        public FirefoxOptions options() {
            FirefoxOptions o = new FirefoxOptions();
            String[] size = Configuration.windowSize().split(",");
            o.addArguments("--width=" + size[0].trim(), "--height=" + size[1].trim());
            if (Configuration.headless()) {
                o.addArguments("-headless");
            }
            return o;
        }

        @Override
        public WebDriver createLocal() {
            return new FirefoxDriver(options());
        }
    },

    EDGE {
        @Override
        public EdgeOptions options() {
            EdgeOptions o = new EdgeOptions();
            o.addArguments("--window-size=" + Configuration.windowSize());
            if (Configuration.headless()) {
                o.addArguments("--headless=new");
            }
            return o;
        }

        @Override
        public WebDriver createLocal() {
            return new EdgeDriver(options());
        }
    },

    /** macOS only. Run `safaridriver --enable` once. Safari has no headless mode. */
    SAFARI {
        @Override
        public SafariOptions options() {
            return new SafariOptions();
        }

        @Override
        public WebDriver createLocal() {
            return new SafariDriver(options());
        }
    };

    public abstract Capabilities options();

    public abstract WebDriver createLocal();

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported browser '" + name
                    + "'. Use one of: chrome, firefox, edge, safari", e);
        }
    }

    private static boolean isLinuxCi() {
        return System.getenv("CI") != null && System.getProperty("os.name").toLowerCase().contains("linux");
    }
}
