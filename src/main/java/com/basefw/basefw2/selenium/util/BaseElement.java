package com.basefw.basefw2.selenium.util;

import com.basefw.ulti.BaseLog;
import com.basefw.ulti.JSComponentHelper;
import com.basefw.ulti.WaitCreator;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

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

    private WebElement getLastRefreshedElement(Integer time){
        try {
            return refresh();
        } catch (StaleElementReferenceException e){
            if (time > 0 )
                return this.getLastRefreshedElement(time - 1);
            else
                throw e;
        }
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

    public void click(){
        logInfo("click on "+getName());
        getLastRefreshedElement().click();
    }

    public void clickByJs(){
        logInfo("ClickJS on "+getName());
        JavascriptExecutor executor = (JavascriptExecutor) getDriver();
        executor.executeScript("argument[0].click()", getLastRefreshedElement());
    }

    public void clickByAction(){
        logInfo("ClickByAction on : "+getName());
        new Actions(getDriver()).click(getLastRefreshedElement()).build().perform();
    }

    public void rightClickByAction(){
        logInfo("RightClickByAction on : "+getName());
        new Actions(getDriver()).contextClick(getLastRefreshedElement()).build().perform();
    }

    public void clickButton(){
        logInfo("click Button on: "+getName());
        getLastRefreshedElement();
        BaseElement baseElement = findBaseElement(By.xpath(".[@id and self::button] | .//button[@id] | / ancestor::button[@id]"));
        baseElement.clickAndClickByJs();
    }

    public void doubleClick(){
        logInfo("Double Click on "+getName());
        WebElement element = getLastRefreshedElement();
        JSComponentHelper.scrollToElement(element);
        final Actions actions = new Actions(getDriver());
        actions.doubleClick(element).build().perform();
    }

    public void clickAndClickByJs(){
        logInfo("clickAndClickByJs on "+getName());
        try {
            click();
        }
        catch (WebDriverException e){
            logInfo("Element is not clickable. Try to click by javascript");
            clickByJs();
        }
    }

    public void submit(){
        logInfo("submit on: "+getName());
        getLastRefreshedElement().submit();
    }

    public void sendKeys(CharSequence... keysToSend){
        logInfo("sendKeys on "+getName());
        getLastRefreshedElement().sendKeys(keysToSend);
    }

    public void setTextAndCheckValue(String value){
        logInfo("clearAndSetText - \"" + value + "\"");
        AtomicReference<String> actualText = new AtomicReference<>("");
        final FluentWait<WebDriver> wait = new FluentWait<>(getDriver()).withTimeout(Duration.ofSeconds(DeFAULT_TIME_OUT))
                .ignoring(WebDriverException.class)
                .withMessage(() -> String.format("Can't set value - Expected value: \"%s\" - Actual value: \"%s\"", value, actualText.get()));
        wait.until(d -> {
            this.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            this.sendKeys(value);
            actualText.set(this.getAttributeValue());
            return actualText.get().equals(value);
        });
    }

    public void scrollIntoView(){
        logInfo("scrollIntoView on "+getName());
        WebElement element = getLastRefreshedElement();
        ((JavascriptExecutor) getDriver()).executeScript("argument[0].scrollIntoView(true);", element);
    }

    public void clear(){
        logInfo("clear on "+getName());
        getLastRefreshedElement().clear();
    }

    public String getTagName(){
        String tagName = getLastRefreshedElement().getTagName();
        logInfo("getTagName on "+getName()+ " = " + tagName);
        return tagName;
    }

    public String getAttribute(String name){
        String attribute = getLastRefreshedElement().getAttribute(name);
        logInfo(String.format("getAttribute '%s' on %s = '%s'", name, getName(), attribute));
        return attribute;
    }

    public String getAttributeValue(){
        String value = getLastRefreshedElement().getAttribute("value");
        logInfo(String.format("getAttribute 'value' on %s = '%s'", getName(), value));
        return value;
    }

    public boolean hasAttribute(String name) {
        boolean b = getLastRefreshedElement().getAttribute(name) != null;
        logInfo(String.format("%s has%s attribute %s", getName(), b ? "":" not", name));
        return b;
    }

    public boolean isSelected() {
        boolean b = getLastRefreshedElement().isSelected();
        logInfo(String.format("%s is%s selected", getName(), b ? "":" not"));
        return b;
    }

    public boolean isEnabled() {
        boolean b = getLastRefreshedElement().isEnabled();
        logInfo(String.format("%s is%s enabled", getName(), b ? "":" not"));
        return b;
    }

    public String getText(){
        String value = getLastRefreshedElement().getText();
        logInfo(String.format("get Text on %s = '%s'", getName(), value));
        return value;
    }

    public List<WebElement> findElements(By by){
        return getLastRefreshedElement().findElements(by);
    }

    public List<BaseElement> findBaseElements(By by){
        List<WebElement> elements = findElements(by);
        ArrayList<BaseElement> result = new ArrayList<>(elements.size());
        for (int i = 0; i < elements.size(); i++) {
            result.add(new BaseElement(this, by, i));
        }
        return result;
    }

    public List<BaseElement> findBaseElements(By by, String name){
        List<WebElement> elements = findElements(by);
        ArrayList<BaseElement> result = new ArrayList<>(elements.size());
        for (int i = 0; i < elements.size(); i++) {
            result.add(new BaseElement(this, by, i).setName(name + String.format("[%d]", i)));
        }
        return result;
    }

    public BaseElement findBaseElement(By by){
        return new BaseElement(this, by);
    }

    public boolean isDisplayed(){
        boolean displayed = false;
        try {
            displayed = getLastRefreshedElement().isDisplayed();
        }catch (NoSuchElementException | TimeoutException | IndexOutOfBoundsException e){
            displayed = false;
        }
        logInfo(String.format("%s is%s displayed", getName(), displayed ? "" : " not"));
        return displayed;
    }

    public boolean isDisplayed(Integer timeOutInSecond){
        FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(timeOutInSecond);
        webDriverFluentWait.ignoring(TimeoutException.class, NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        Boolean until = webDriverFluentWait.until(d-> isDisplayed());
        boolean displayed = until != null;
        return displayed;
    }

    public boolean isNotDisplayed(){
        boolean displayed = false;
        try {
            displayed = !refresh(Duration.ofMillis(500)).isDisplayed();
        }catch (NoSuchElementException | TimeoutException | IndexOutOfBoundsException e){
            displayed = true;
        }
        logInfo(String.format("%s is%s displayed", getName(), (!displayed) ? "" : " not"));
        return displayed;
    }

    public boolean isNotDisplayed(Integer timeOutInSecond){
        FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(timeOutInSecond);
        webDriverFluentWait.ignoring(TimeoutException.class, NoSuchElementException.class);
        Boolean until = webDriverFluentWait.until(d-> isNotDisplayed());
        boolean b = until != null;
        return b;
    }

    public Point getLocation(){
        Point location = getLastRefreshedElement().getLocation();
        logInfo(String.format("%s located at %s", getName(), location.toString()));
        return location;
    }

    public Dimension getSize(){
        Dimension size = getLastRefreshedElement().getSize();
        logInfo(String.format("%s has size %s", getName(), size.toString()));
        return size;
    }

    public String getCssValue(String propertyName){
        String cssValue = getLastRefreshedElement().getCssValue(propertyName);
        logInfo(String.format("%s has cssValue '%s' = %s",getName(), propertyName, cssValue));
        return cssValue;
    }

    public <X> X getScreenshotAs(OutputType<X> target) throws WebDriverException {
        return getLastRefreshedElement().getScreenshotAs(target);
    }

    public void switchIframe(){
        logInfo("Switch to iframe " +getName());
        getDriver().switchTo().frame(this.refresh());
    }

    public MyElementWait waitLib(){
        return wait;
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

        public BaseElement waitForDisplay(){
            logInfo("wait for display" + baseElement.getName());
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            wait.waitForDisplay(webDriverFluentWait);
            return this.baseElement;
        }

        public BaseElement waitForDisplayNoThrowException(FluentWait<WebDriver> wait){
            logInfo("waitForDisplayNoThrowException "+ baseElement.getName());
            try {
                wait.until(driver -> {
                    try {
                        WebElement lastRefreshedElement = baseElement.getLastRefreshedElement();
                        return lastRefreshedElement != null && lastRefreshedElement.isDisplayed();
                    }
                    catch (NoSuchElementException e){
                        return false;
                    }
                });
            }catch (TimeoutException e){

            }
            return  this.baseElement;
        }

        public BaseElement waitForDisplayNoThrowException() {
            logInfo("waitForDisplayNoThrowException " + baseElement.getName());
            FluentWait<WebDriver> wait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            waitForDisplayNoThrowException(wait);
            return this.baseElement;
        }

        public BaseElement waitForNotDisplay(FluentWait<WebDriver> wait){
            logInfo("waitForNotDisplay "+ baseElement.getName());
            wait.ignoring(StaleElementReferenceException.class)
                    .until(driver -> {
                        return baseElement.isNotDisplayed(0);
                    });
            return this.baseElement;
        }

        public BaseElement waitForNotDisplay(){
            logInfo("waitForNotDisplay "+ baseElement.getName());
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            waitForNotDisplay(webDriverFluentWait);
            return this.baseElement;
        }

        public BaseElement waitForEnable(FluentWait<WebDriver> wait){
            logInfo("waitForEnable "+ baseElement.getName());
            wait.until(driver->{
               try {
                   WebElement lastRefreshedElement = baseElement.getLastRefreshedElement();
                   return lastRefreshedElement != null && lastRefreshedElement.isEnabled();
               }
               catch (NoSuchElementException e){
                   return false;
               }
            });
            return this.baseElement;
        }

        public BaseElement waitForEnable(){
            logInfo("waitForEnable "+ baseElement.getName());
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            waitForEnable(webDriverFluentWait);
            return this.baseElement;
        }

        public BaseElement waitForSpinning(int timeInitSpinnerInSecond, long waitTimeForSpinnerDisappearInSecond){
            logInfo("waitForSpinning " + baseElement.getName());
            if(this.baseElement.isDisplayed(timeInitSpinnerInSecond)){
                this.baseElement.waitLib().waitForNotDisplay(WaitCreator.webDriverWaiter(waitTimeForSpinnerDisappearInSecond));
            }else{
                logDebug("Warning Spinning is not appear. Do we neet to wait here "+baseElement.getName());
            }
            return this.baseElement;
        }

        public BaseElement waitForSpinning(int delayTimeInSecond, FluentWait<WebDriver> wait){
            logInfo("waitForSpinning "+baseElement.getName());
            if(this.baseElement.isDisplayed(delayTimeInSecond)){
                this.baseElement.waitLib().waitForNotDisplay();
            }
            return this.baseElement;
        }

        public BaseElement waitForSelected(FluentWait<WebDriver> wait){
            logInfo("waitForSelected "+baseElement.getName());
            wait.until(driver->{
                try {
                    WebElement element = baseElement.getLastRefreshedElement();
                    return element!=null && element.isSelected();
                }catch (NoSuchElementException e){
                    return false;
                }
            });
            return this.baseElement;
        }

        public BaseElement waitForSelected(){
            logInfo("waitForSelected "+baseElement.getName());
            WaitCreator.webDriverWaiter(60);
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            waitForSelected(webDriverFluentWait);
            return this.baseElement;
        }

        public BaseElement waitForElementHasAttribute(FluentWait<WebDriver> wait, String... attributes){
            logInfo(String.format("waitForElement %s HasAttribute %s", baseElement.getName(), attributes));
            wait.until(driver->{
                try{
                    WebElement lastRefreshedElement = baseElement.getLastRefreshedElement();
                    if (lastRefreshedElement!=null){
                        for (int i = 0; i < attributes.length; i++) {
                            String attribute = lastRefreshedElement.getAttribute(attributes[i]);
                            if (attribute == null){
                                return false;
                            }
                        }
                    }
                    return true;
                }catch (NoSuchElementException e){
                    return false;
                }
            });
            return this.baseElement;
        }

        public BaseElement waitForElementHasAttribute(String... attributes){
            logInfo(String.format("waitForElement %s HasAttribute %s", baseElement.getName(), attributes));
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            webDriverFluentWait.until(driver->{
                try {
                    WebElement lastRefreshedElement = baseElement.getLastRefreshedElement();
                    if (lastRefreshedElement!=null){
                        for (String s : attributes) {
                            String attribute = lastRefreshedElement.getAttribute(s);
                            if(attribute == null){
                                return false;
                            }
                        }
                    }
                    return true;
                }catch (NoSuchElementException e){
                    return false;
                }
            });
            return this.baseElement;
        }

        public BaseElement waitContainsText(FluentWait<WebDriver> wait,String text){
            logInfo(String.format("waiFor %s contains %s", baseElement.getName(), text));
            wait.ignoring(StaleElementReferenceException.class).until(d-> this.baseElement.refresh().getText().contains(text));
            return this.baseElement;
        }

        public BaseElement waitContainsText(String text){
            logInfo(String.format("waiFor %s contains %s", baseElement.getName(), text));
            FluentWait<WebDriver> webDriverFluentWait = WaitCreator.webDriverWaiter(DeFAULT_TIME_OUT);
            webDriverFluentWait.ignoring(StaleElementReferenceException.class).until(d-> this.baseElement.refresh().getText().contains(text));
            return this.baseElement;
        }
    }

}
