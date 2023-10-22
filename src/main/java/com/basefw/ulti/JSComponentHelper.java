package com.basefw.ulti;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import static com.basefw.ulti.DriverSessionHolder.getDriver;

public class JSComponentHelper {
    public static void scrollToElement(WebElement element){
        JavascriptExecutor executor = (JavascriptExecutor) getDriver();
        executor.executeScript("argument[0].scrollIntoView(true);", element);
    }
}
