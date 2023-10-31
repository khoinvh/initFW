package com.basefw.tests;

import com.basefw.basefw2.selenium.util.Configuration;
import com.basefw.basefw2.selenium.util.Grid;
import com.basefw.ulti.BaseLog;
import com.basefw.ulti.DriverSession;
import com.basefw.ulti.DriverSessionHolder;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

import java.time.Duration;
import java.util.Random;

public class AbstractWebDriverTestCase {

    private static boolean isRunningRemote = false;

    @BeforeTest
    public void beforeTest(){
        BaseLog.info("Running before test at " +this.getClass().getName());
        initDriver();
    }

    @AfterTest
    public void afterTest(){
        BaseLog.info("Running after test at " +this.getClass().getName());
        quitDriver();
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
        Random rand = new Random();
        int randomNumber = rand.nextInt(900) + 100;
        return String.valueOf(randomNumber); //set operator later;
    }

    private void quitDriver(){
        try {
            fetchStatusAndExistingSessions();
            DriverSessionHolder.quitDriver();
        }catch ( final WebDriverException couldNotQuitWebDriverException){
            BaseLog.warn("Could not quit web driver "+ couldNotQuitWebDriverException);
        }finally {
            DriverSessionHolder.reset();
        }
    }

    private void fetchStatusAndExistingSessions(){
        try{
            BaseLog.info("Fetch remote executor status");
        } catch (Exception e){
            BaseLog.warn(String.format("Could not get session on %s", ""));
        }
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
