package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.demo.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Simulates a regression, to show how a failure looks in the report (retry, screenshot, log, History).
 * Passes normally; with -Ddemo.fail=true it expects the wrong message and fails:
 *   ./run-tests.sh                    (passes)
 *   ./run-tests.sh -Ddemo.fail=true   ("bug" appears)
 * Delete this class before delivering the framework to a client.
 */
@Feature("Demo: failure report")
public class FailDemoTest extends BaseTest {

    @Test
    @Description("Invalid login shows an error (fails on purpose with -Ddemo.fail=true)")
    public void invalidLoginErrorMessage() {
        String expected = Boolean.getBoolean("demo.fail") ? "Welcome back!" : "Your username is invalid!";
        LoginPage loginPage = new LoginPage().openPage().submitCredentials("wronguser", "whatever");
        assertThat(loginPage.getFlashMessage())
                .as("Error message after invalid login")
                .contains(expected);
    }
}
