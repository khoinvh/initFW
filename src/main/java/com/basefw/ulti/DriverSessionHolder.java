package com.basefw.ulti;

import com.basefw.basefw2.selenium.util.Grid;
import com.basefw.tests.AbstractWebDriverTestCase.WebDriverKind;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;

import static org.assertj.core.api.Assertions.assertThat;

public class DriverSessionHolder {
    private static final Logger LOGGER = LogManager.getLogger();

    private static DriverSession driverSession;

    public static void setDriver(final WebDriver webDriver, final String identify, final Grid grid, WebDriverKind webDriverKind, String className){
        LOGGER.info("Set webDriver in thread local for "+ identify + " on " + grid.getName());
        driverSession = new DriverSession(webDriver, identify, grid, webDriverKind, className);
        String manhinh = System.getenv("manhinh");
        if (manhinh!=null){
            if (manhinh.toUpperCase().startsWith("P"))
                webDriver.manage().window().setPosition(new Point(1900, 700));
            else if (manhinh.toUpperCase().startsWith("T"))
                webDriver.manage().window().setPosition(new Point(-1900, 700));
        }
    }

    public static WebDriver getDriver() {
        assertThat(driverSession).isNotNull();
        return driverSession.getDriver();
    }

    public static WebDriverKind getWebDriverKind(){
        assertThat(driverSession).isNotNull();
        return driverSession.getWebDriverKind();
    }

    public static String getSessionIdentifier(){
        assertThat(driverSession).isNotNull();
        return driverSession.getSessionIdentifier();
    }

    public static void setSessionIdentifier(String identifier){
        assertThat(driverSession).isNotNull();
        driverSession.setSessionIdentifier(identifier);
    }

    public static Grid getCurrentGrid(){
        assertThat(driverSession).isNotNull();
        return getDriverSession().getGrid();
    }

    public static DriverSession getDriverSession() {
        return driverSession;
    }

    public static void reset(){
        LOGGER.info("Remove webDriver from threadLocal");
        driverSession = null;
    }

    public static void quitDriver(){
        if (driverSession == null) {
            return;
        }
        LOGGER.info("Quit webDriver for " + getSessionIdentifier());
        Thread quitThread = null;
        quitThread = new Thread(new Runnable() {
            @Override
            public void run() {
                getDriver().quit();
            }
        });
        quitThread.start();
        try {
            quitThread.join(45000); // this will wait max second the thread finishes
        }catch (InterruptedException e){
            LOGGER.warn("Quit thread was interrupted", e);
        }

        if (quitThread.isAlive()){
            // The quit thread still alive, try to interrupt it and continue to main thread
            final Exception exception = new Exception();
            exception.setStackTrace(quitThread.getStackTrace());
            LOGGER.warn("Quit thread is stuck", exception);
            quitThread.interrupt();
        } else {
            LOGGER.info("Quit webDriver successfully");
        }
    }

    public static boolean hasDriverSessionSet() {return driverSession!= null; }
}
