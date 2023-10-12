package com.basefw.basefw2.selenium.util;

import com.basefw.ulti.DriverSessionHolder;
import org.openqa.selenium.WebDriver;

public interface UseWebDriverObj {
    default WebDriver getDriver(){ return DriverSessionHolder.getDriver(); }
}
