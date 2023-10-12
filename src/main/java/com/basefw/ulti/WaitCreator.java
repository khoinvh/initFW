package com.basefw.ulti;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.temporal.TemporalUnit;

public class WaitCreator {
    public static FluentWait<WebDriver> webDriverWaiter (long timeoutInSecond){
        return new WebDriverWait(DriverSessionHolder.getDriver(), Duration.ofSeconds(timeoutInSecond));
    }

    public static FluentWait<WebDriver> webDriverWaiter (Duration duration){
        return new FluentWait<>(DriverSessionHolder.getDriver()).withTimeout(duration);
    }
}
