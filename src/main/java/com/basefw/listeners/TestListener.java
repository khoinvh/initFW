package com.basefw.listeners;

import com.basefw.config.Configuration;
import com.basefw.utils.BaseLog;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Logs a readable summary of each result and fills the Environment box of the Allure report. */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        Properties env = new Properties();
        env.setProperty("Base URL", String.valueOf(Configuration.baseUrl()));
        String browser = context.getCurrentXmlTest().getParameter("browser");
        env.setProperty("Browser", System.getProperty("browser", browser != null ? browser : Configuration.browser()));
        env.setProperty("Headless", String.valueOf(Configuration.headless()));
        env.setProperty("Grid", Configuration.remoteUrl() != null ? Configuration.remoteUrl() : "local");
        env.setProperty("Suite", context.getSuite().getName());
        env.setProperty("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        env.setProperty("Java", System.getProperty("java.version"));
        Path dir = Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));
        try {
            Files.createDirectories(dir);
            try (Writer w = Files.newBufferedWriter(dir.resolve("environment.properties"), StandardCharsets.UTF_8)) {
                env.store(w, null);
            }
        } catch (IOException e) {
            BaseLog.warn("Could not write Allure environment: " + e.getMessage());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        BaseLog.error(result.getMethod().getQualifiedName() + " FAILED: " + result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        BaseLog.warn(result.getMethod().getQualifiedName() + (result.wasRetried() ? " failed, will retry" : " SKIPPED"));
    }

    @Override
    public void onFinish(ITestContext context) {
        BaseLog.info(String.format("Finished '%s': %d passed, %d failed, %d skipped",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size()));
    }
}
