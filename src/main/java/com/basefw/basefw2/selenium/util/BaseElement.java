package com.basefw.basefw2.selenium.util;

import com.basefw.ulti.BaseLog;
import com.basefw.ulti.WaitCreator;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BaseElement implements UseWebDriverObj{
    static String DEFAULT_NAME = "_";
    static long DeFAULT_TIME_OUT = 90;
    BaseElement parent;
    By by;
    Integer index;
    WebElement thisWebElement;
    MyElementWait wait = new MyElementWait(this);

    String eleName = DEFAULT_NAME;

    boolean alreadyLog = false;

    public BaseElement(BaseElement b){
        this.parent = b.parent;
        this.by = b.by;
        this.index = b.index;
        this.eleName = b.eleName;
    }

    public String getBy(){
        if (parent!=null){
            if (index != null)
                return parent.getBy() + String.format("- Index %d", index) + "->" + by.toString();
            else
                return parent.getBy() +"->" + by.toString();
        } else
            return by.toString();
    }

    public String getName(){
        String id = "@" + this.toString().split("@")[1];
        String name = eleName + id;
        if (eleName == DEFAULT_NAME){
            name = DEFAULT_NAME + id;
        }
        return  "[BaseElement-"+name+"]";
    }

    public BaseElement setName(String name){
        this.eleName = name;
        return this;
    }

    public String getSelector(){
        String parentName = "";
        String arrowIfHasParent = "";
        String index = "";
        String id = "@" + this.toString().split("@")[1];
        if (parent != null){
            parentName = parent.getName();
            arrowIfHasParent = "->";
        }
        if (this.index != null) index = String.format("[%d]", this.index);
        return "by {" + parentName + index + arrowIfHasParent +by.toString() + "}";
    }

    public BaseElement(BaseElement baseElement, String xpathString) { this(baseElement, new By.ByXPath(xpathString));}

    public BaseElement(BaseElement parent, By by, Integer index){
        this.parent = parent;
        this.by = by;
        this.index = index;
    }

    public BaseElement(By by, Integer index){
        this.by = by;
        this.index = index;
    }

    public BaseElement(By by){
        this.by = by;
    }

    public BaseElement(String xpathString){
        this(new By.ByXPath(xpathString));
    }

    public BaseElement(BaseElement parent, By by){
        this.parent = parent;
        this.by = by;
    }

    private WebElement getLastRefreshedElement(){
        try {
            try {
                if (thisWebElement != null && !ExpectedConditions.stalenessOf(thisWebElement).apply(getDriver()))
                    return thisWebElement;
                else
                    return refresh();
            } catch (StaleElementReferenceException | NoSuchElementException e){
                if (e instanceof InvalidSelectorException)
                    throw e;
                return this.getLastRefreshedElement(3);
            }
        } catch (TimeoutException timeoutException){
            logError("Can't fount element "+ this.by.toString());
            throw timeoutException;
        }
    }

    public WebElement refresh(Duration timeout){
        logSearch1stTime();
        FluentWait<WebDriver> defaultWait = getDefaultWait();
        defaultWait.ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
        if (timeout!=null)
            defaultWait.withTimeout(timeout);
        if (getDriver() == null)
            getDriver();
        if (index == null){
            if (parent == null)
                thisWebElement = defaultWait.until(d -> getDriver().findElement(by));
            else
                thisWebElement = defaultWait.until(d -> parent.refresh().findElement(by));
        } else {
            if (parent == null)
                thisWebElement = getDriver().findElements(this.by).get(index);
            else
                thisWebElement = parent.refresh().findElements(this.by).get(index);
        }
        return thisWebElement;
    }

    private void logSearch1stTime() {
        if (!this.alreadyLog) {
            logDebug("Find element " + getName() + " " + getSelector());
            this.alreadyLog = true;
        }
    }

    public WebElement refresh(){
        logSearch1stTime();
        return refresh(null);
    }

    private WebElement getLastRefreshedElement(int time){
        try {
            return refresh();
        } catch (StaleElementReferenceException e){
            if (time > 0 )
                return this.getLastRefreshedElement(time - 1);
            else
                throw e;
        }
    }

    public class MyElementWait {

        BaseElement baseElement;

        private MyElementWait(BaseElement baseElement) {this.baseElement = baseElement; }

        public BaseElement waitForDisplay(FluentWait<WebDriver> wait){
            logInfo("wait for display " + baseElement.getName());
            if (wait instanceof WebDriverWait) {
                (wait).ignoring(TimeoutException.class, NoSuchElementException.class);
            }
            wait.until(driver -> {
                try {
                    WebElement lastRefreshElement = baseElement.getLastRefreshedElement();
                    return lastRefreshElement!=null && lastRefreshElement.isDisplayed();
                } catch (NoSuchElementException e){
                    return false;
                }
            });
            return this.baseElement;
        }
    }

    public BaseElement waitForDisplay(){
        logInfo("wait for display" + wait.baseElement.getName());
        FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
        wait.waitForDisplay(webDriverFluentWait);
        return this.wait.baseElement;
    }

    private void logInfo(String log) {
        BaseLog.info(log);
    }
    private void logDebug(String log) {
        BaseLog.debug(log);
    }
    private void logError(String log) {
        BaseLog.error(log);
    }

    private FluentWait<WebDriver> getDefaultWait(){
        return WaitCreator.webDriverWaiter(Duration.ofSeconds(3));
    }
}
