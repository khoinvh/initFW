package com.basefw.ulti;

import com.basefw.basefw2.selenium.Grid;
import com.basefw.tests.AbstractWebDriverTestCase.WebDriverKind;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public class DriverSession {

    private WebDriver driver;

    private WebDriverKind webDriverKind;

    private String sessionIdentifier;

    private Grid grid;

    public DriverSession(final WebDriver driver, final String identifier, final Grid grid, WebDriverKind webDriverKind, String className){
        setDriver(driver);
        setDriverKind(webDriverKind);
        setGrid(grid);
        setSessionIdentifier(identifier);
    }

    private void setGrid(Grid grid){
        if (grid!=null){
            this.grid = grid;
        }else{
            this.grid = new Grid(null, "LOCAL");
        }
    }

    public Grid getGrid(){
        return grid;
    }

    private void setDriver(WebDriver driver){this.driver = driver; }

    public WebDriver getDriver(){return driver;}

    private void setDriverKind(WebDriverKind driverKind) {this.webDriverKind = driverKind;}

    public WebDriverKind getWebDriverKind(){return webDriverKind;}

    public void setSessionIdentifier(String sessionIdentifier) {this.sessionIdentifier = sessionIdentifier;}

    public String getSessionIdentifier() { return sessionIdentifier;}
}
