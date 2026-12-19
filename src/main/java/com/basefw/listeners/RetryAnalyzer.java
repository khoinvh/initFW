package com.basefw.listeners;

import com.basefw.config.Configuration;
import com.basefw.utils.BaseLog;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to retry.count times (default 1) to absorb environment flakiness. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < Configuration.retryCount()) {
            attempts++;
            BaseLog.warn(String.format("Retrying %s (%d/%d)", result.getMethod().getMethodName(),
                    attempts, Configuration.retryCount()));
            return true;
        }
        return false;
    }
}
