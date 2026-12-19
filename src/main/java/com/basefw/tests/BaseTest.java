package com.basefw.tests;

import com.basefw.config.Configuration;
import com.basefw.driver.BrowserType;
import com.basefw.driver.DriverManager;
import com.basefw.listeners.AllureAttachListener;
import com.basefw.listeners.ShardInterceptor;
import com.basefw.listeners.TestListener;
import com.basefw.utils.BaseLog;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.lang.reflect.Method;

/**
 * Every UI test class extends this. Each test method gets its own fresh browser, so tests are
 * independent and can run in parallel (parallel="methods" in testng.xml).
 *
 * Browser priority: -Dbrowser on the command line > &lt;parameter name="browser"&gt; in testng.xml > config.properties.
 */
@Listeners({TestListener.class, AllureAttachListener.class, ShardInterceptor.class})
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUpDriver(@Optional String suiteBrowser, Method method) {
        String browser = System.getProperty("browser") != null ? System.getProperty("browser")
                : suiteBrowser != null ? suiteBrowser : Configuration.browser();
        BaseLog.startTestLog();
        BaseLog.info(String.format("=== START %s.%s on %s", getClass().getSimpleName(), method.getName(), browser));
        DriverManager.start(BrowserType.from(browser));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver(ITestResult result) {
        // Screenshot and log are attached by AllureAttachListener, which runs before this method
        BaseLog.info(String.format("=== END %s -> %s", result.getMethod().getMethodName(), status(result)));
        DriverManager.quit();
        BaseLog.stopTestLog();
    }

    private static String status(ITestResult r) {
        switch (r.getStatus()) {
            case ITestResult.SUCCESS:
                return "PASSED";
            case ITestResult.FAILURE:
                return "FAILED";
            case ITestResult.SKIP:
                return "SKIPPED";
            default:
                return String.valueOf(r.getStatus());
        }
    }
}
