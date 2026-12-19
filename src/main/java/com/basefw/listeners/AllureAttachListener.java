package com.basefw.listeners;

import com.basefw.utils.BaseLog;
import com.basefw.utils.ScreenshotUtil;
import io.qameta.allure.Allure;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

/**
 * Runs right after each @Test method, while the browser is still open and before @AfterMethod.
 * Attaches to the test in Allure: a screenshot if it failed, and the test's own log.
 */
public class AllureAttachListener implements IInvokedMethodListener {

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod()) {
            return;
        }
        if (!result.isSuccess()) {
            if (result.getThrowable() != null) {
                BaseLog.error("FAILED: " + result.getThrowable().toString().trim());
            }
            ScreenshotUtil.capture(result.getMethod().getMethodName() + "_FAILED");
        }
        String log = BaseLog.currentTestLog();
        if (!log.isEmpty()) {
            Allure.addAttachment("Execution log", "text/plain", log, "txt");
        }
    }
}
