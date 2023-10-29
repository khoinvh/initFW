package com.basefw.tests;

import com.basefw.basefw2.selenium.util.Configuration;
import com.basefw.basefw2.selenium.util.Grid;
import com.basefw.ulti.BaseLog;
import com.basefw.ulti.DriverSession;
import com.basefw.ulti.DriverSessionHolder;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.assertj.core.description.Description;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class AbstractWebDriverTestCase {

    private static boolean isRunningRemote = false;

    @BeforeTest
    public void beforeTest(){
        initDriver();
        BaseLog.info("123");
    }

    @AfterTest
    public void b(){
        BaseLog.info("quit");
    }

    private void initDriver(){
        final DriverSession currentDriverSession = DriverSessionHolder.getDriverSession();
        if (currentDriverSession != null){ // we have a driver running
            try{
                BaseLog.info("try to reuse driver");

            }catch (final WebDriverException we){

            }
        }
        if (!DriverSessionHolder.hasDriverSessionSet()){
            WebDriver driver = getWebDriver(WebDriverKind.Chromes);
            driver.manage().deleteAllCookies();
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(120));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(90));
        }

    }

    protected WebDriver getWebDriver(final WebDriverKind webDriverKind){
        return getWebDriver(webDriverKind, true);
    }

    private WebDriver getWebDriver(final WebDriverKind webDriverKind, final boolean retry){
        final String remoteURL = Configuration.getSeleniumRemoteURL();

        BaseLog.debug(String.format("Create a new browser '%s'", webDriverKind));
        WebDriver webDriver = null;
        Grid grid = null;
        if(remoteURL != null){
            //handle remote
        }
        else{
            isRunningRemote = false;
            webDriver = webDriverKind.getInstance();
            grid = new Grid(null, "local");
        }
        
        DriverSessionHolder.setDriver(webDriver, getDriverSessionIdentifier(), grid, webDriverKind, this.getClass().getCanonicalName());
        return webDriver;
    }

    private String getDriverSessionIdentifier(){
        return "123"; //set operator later;
    }

    public enum WebDriverKind{
        Chromes(){

            @Override
            public WebDriver getInstance(){
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver();
            }
        };

        protected abstract WebDriver getInstance();
    }
}
