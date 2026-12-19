package com.basefw.utils;

import com.basefw.driver.DriverManager;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private static final Path DIR = Paths.get("target", "screenshots");

    private ScreenshotUtil() {
    }

    /**
     * Takes a screenshot of the current browser, attaches it to the Allure report and saves it under
     * target/screenshots. Returns the saved file, or null if there is no browser.
     */
    public static Path capture(String name) {
        if (!DriverManager.hasDriver()) {
            return null;
        }
        try {
            byte[] png = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), "png");
            Files.createDirectories(DIR);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            Path file = DIR.resolve(name.replaceAll("[^A-Za-z0-9._-]", "_") + "_" + stamp + ".png");
            Files.write(file, png);
            BaseLog.info("Screenshot saved: " + file);
            return file;
        } catch (IOException | RuntimeException e) {
            BaseLog.warn("Could not take screenshot: " + e.getMessage());
            return null;
        }
    }
}
