package com.basefw.utils;

import com.basefw.driver.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

public final class JsHelper {

    private JsHelper() {
    }

    public static Object execute(String script, Object... args) {
        return ((JavascriptExecutor) DriverManager.getDriver()).executeScript(script, args);
    }

    public static void scrollToElement(WebElement element) {
        execute("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    public static void click(WebElement element) {
        execute("arguments[0].click();", element);
    }

    public static void highlight(WebElement element) {
        execute("arguments[0].style.outline='3px solid red';", element);
    }

    /** True once document.readyState is 'complete'. */
    public static boolean isPageLoaded() {
        return "complete".equals(execute("return document.readyState;"));
    }
}
