package com.basefw.utils;

import com.basefw.driver.DriverManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Native JavaScript alert / confirm / prompt dialogs. */
public final class AlertHelper {

    private AlertHelper() {
    }

    public static Alert waitForAlert() {
        return WaitCreator.webDriverWaiter()
                .withMessage(() -> "No alert appeared")
                .until(ExpectedConditions.alertIsPresent());
    }

    public static String getText() {
        return waitForAlert().getText();
    }

    /** Clicks OK. Returns the alert text. */
    public static String accept() {
        Alert alert = waitForAlert();
        String text = alert.getText();
        BaseLog.action("accept alert: " + text);
        alert.accept();
        return text;
    }

    /** Clicks Cancel. Returns the alert text. */
    public static String dismiss() {
        Alert alert = waitForAlert();
        String text = alert.getText();
        BaseLog.action("dismiss alert: " + text);
        alert.dismiss();
        return text;
    }

    /** Types into a prompt() dialog and clicks OK. */
    public static void sendTextAndAccept(String value) {
        Alert alert = waitForAlert();
        BaseLog.action("type \"" + value + "\" into prompt and accept");
        alert.sendKeys(value);
        alert.accept();
    }

    public static boolean isPresent() {
        try {
            DriverManager.getDriver().switchTo().alert();
            return true;
        } catch (NoAlertPresentException e) {
            return false;
        }
    }
}
