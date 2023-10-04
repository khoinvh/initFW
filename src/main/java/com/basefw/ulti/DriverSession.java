package com.basefw.ulti;

import com.basefw.tests.AbstractWebDriverTestCase.WebDriverKind;
import org.openqa.selenium.WebDriver;

public class DriverSession {
    private WebDriver driver;

    private WebDriverKind webDriverKind;

    private String sessionIdentifier;

    public DriverSession(final WebDriver driver, final String identifier, WebDriverKind webDriverKind, String className){
        setDriver(driver);
        setDriverKind(webDriverKind);
        setSessionIdentifier(identifier);
    }

    private void setDriver(WebDriver driver){this.driver = driver; }

    public WebDriver getDriver(){return driver;}

    private void setDriverKind(WebDriverKind driverKind) {this.webDriverKind = driverKind;}

    public WebDriverKind getWebDriverKind(){return webDriverKind;}

    private void setSessionIdentifier(String sessionIdentifier) {this.sessionIdentifier = sessionIdentifier;}

    public String getSessionIdentifier() { return sessionIdentifier;}
}
