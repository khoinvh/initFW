package com.basefw.core;

import com.basefw.config.Configuration;
import com.basefw.driver.DriverManager;
import com.basefw.utils.BaseLog;
import com.basefw.utils.JsHelper;
import com.basefw.utils.WaitCreator;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Platform;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A lazy, self-healing wrapper around a locator. The element is looked up when it is used,
 * waited for, and looked up again if it goes stale, so page objects can declare elements as fields.
 */
public class BaseElement {

    private static final Duration QUICK_CHECK = Duration.ofMillis(500);

    private final BaseElement parent;
    private final By by;
    private final Integer index;
    private String name;
    private WebElement cached;
    private final ElementWait wait = new ElementWait();

    public BaseElement(By by) {
        this(null, by, null);
    }

    public BaseElement(String xpath) {
        this(By.xpath(xpath));
    }

    public BaseElement(By by, Integer index) {
        this(null, by, index);
    }

    public BaseElement(BaseElement parent, By by) {
        this(parent, by, null);
    }

    public BaseElement(BaseElement parent, String xpath) {
        this(parent, By.xpath(xpath), null);
    }

    public BaseElement(BaseElement parent, By by, Integer index) {
        this.parent = parent;
        this.by = by;
        this.index = index;
    }

    // ---------------------------------------------------------------- naming

    public BaseElement setName(String name) {
        this.name = name;
        return this;
    }

    public String getName() {
        return "[" + (name != null ? name : "element") + "]";
    }

    /** Full locator chain, e.g. By.id: form -> [2] By.css: input */
    public String getSelector() {
        String self = (index != null ? "[" + index + "] " : "") + by;
        return parent == null ? self : parent.getSelector() + " -> " + self;
    }

    @Override
    public String toString() {
        return getName() + " " + getSelector();
    }

    // ---------------------------------------------------------------- lookup

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    /** Returns the live WebElement, waiting up to the default timeout for it to exist. */
    public WebElement getElement() {
        return getElement(Duration.ofSeconds(Configuration.explicitWaitSeconds()));
    }

    public WebElement getElement(Duration timeout) {
        if (cached != null && !isStale(cached)) {
            return cached;
        }
        try {
            cached = WaitCreator.webDriverWaiter(timeout)
                    .withMessage(() -> "Element not found: " + this)
                    .until(d -> find());
            return cached;
        } catch (TimeoutException e) {
            BaseLog.error("Cannot find " + this);
            throw e;
        }
    }

    private WebElement find() {
        SearchContext context = parent == null ? getDriver() : parent.getElement();
        if (index == null) {
            return context.findElement(by);
        }
        List<WebElement> all = context.findElements(by);
        return all.size() > index ? all.get(index) : null; // null = keep waiting
    }

    /**
     * True if the cached element can no longer be used: removed from the page (stale), or it belongs to
     * another window/iframe after a switch (Chrome then reports "no such element").
     */
    private static boolean isStale(WebElement element) {
        try {
            element.isEnabled();
            return false;
        } catch (WebDriverException e) {
            return true;
        }
    }

    // ---------------------------------------------------------------- actions

    public void click() {
        BaseLog.action("click " + getName());
        waitLib().waitForClickable();
        retryOnStale(() -> getElement().click());
    }

    public void clickByJs() {
        BaseLog.action("click (JS) " + getName());
        JsHelper.click(getElement());
    }

    /** Normal click; falls back to a JS click if something covers the element. */
    public void clickAndClickByJs() {
        try {
            click();
        } catch (WebDriverException e) {
            BaseLog.warn(getName() + " not clickable (" + e.getClass().getSimpleName() + "), using JS click");
            clickByJs();
        }
    }

    public void clickByAction() {
        BaseLog.action("click (Actions) " + getName());
        new Actions(getDriver()).click(getElement()).perform();
    }

    public void doubleClick() {
        BaseLog.action("double click " + getName());
        scrollIntoView();
        new Actions(getDriver()).doubleClick(getElement()).perform();
    }

    public void rightClick() {
        BaseLog.action("right click " + getName());
        new Actions(getDriver()).contextClick(getElement()).perform();
    }

    public void hover() {
        BaseLog.action("hover " + getName());
        new Actions(getDriver()).moveToElement(getElement()).perform();
    }

    public void sendKeys(CharSequence... keys) {
        BaseLog.action("sendKeys " + getName());
        retryOnStale(() -> getElement().sendKeys(keys));
    }

    /**
     * Uploads file(s) through an {@code <input type="file">}: types the absolute path(s) into it, no OS dialog.
     * Works on a Grid too: DriverFactory sets a LocalFileDetector, so the file is sent to the remote node.
     * If the input is hidden (styled upload buttons often hide it), it is made visible first.
     * Use FileHelper.testFile("name") for files in src/test/resources/files.
     */
    public void uploadFile(Path... files) {
        if (files.length == 0) {
            throw new IllegalArgumentException("No file to upload");
        }
        StringBuilder paths = new StringBuilder();
        for (Path file : files) {
            Path absolute = file.toAbsolutePath();
            if (!Files.isRegularFile(absolute)) {
                throw new IllegalArgumentException("File to upload not found: " + absolute);
            }
            paths.append(paths.length() == 0 ? "" : "\n").append(absolute);
        }
        BaseLog.action(String.format("upload %s to %s", paths.toString().replace("\n", ", "), getName()));
        WebElement input = getElement();
        if (!input.isDisplayed()) {
            JsHelper.execute("arguments[0].style.display='block'; arguments[0].style.visibility='visible';"
                    + " arguments[0].style.opacity=1; arguments[0].style.width='1px'; arguments[0].style.height='1px';", input);
        }
        retryOnStale(() -> getElement().sendKeys(paths.toString()));
    }

    public void uploadFile(String file) {
        uploadFile(Paths.get(file));
    }

    public void clear() {
        BaseLog.action("clear " + getName());
        getElement().clear();
    }

    /** Clears the field and types the value. */
    public void setText(String value) {
        BaseLog.action(String.format("set text \"%s\" on %s", value, getName()));
        waitLib().waitForDisplay();
        retryOnStale(() -> {
            WebElement e = getElement();
            e.clear();
            e.sendKeys(value);
        });
    }

    /** Types the value and retries until the field really holds it (for fields with masks or JS handlers). */
    public void setTextAndCheckValue(String value) {
        BaseLog.action(String.format("set text and verify \"%s\" on %s", value, getName()));
        AtomicReference<String> actual = new AtomicReference<>("");
        WaitCreator.webDriverWaiter()
                .ignoring(WebDriverException.class)
                .withMessage(() -> String.format("Cannot set value on %s - expected \"%s\", actual \"%s\"",
                        getName(), value, actual.get()))
                .until(d -> {
                    WebElement e = getElement();
                    e.sendKeys(Keys.chord(selectAllKey(), "a"), Keys.DELETE);
                    e.sendKeys(value);
                    actual.set(e.getAttribute("value"));
                    return value.equals(actual.get());
                });
    }

    private Keys selectAllKey() {
        // Local Mac browsers use Cmd+A; Grid nodes (Linux) and Windows use Ctrl+A
        boolean localMac = Configuration.remoteUrl() == null && Platform.getCurrent().is(Platform.MAC);
        return localMac ? Keys.COMMAND : Keys.CONTROL;
    }

    public void submit() {
        BaseLog.action("submit " + getName());
        getElement().submit();
    }

    public void scrollIntoView() {
        JsHelper.scrollToElement(getElement());
    }

    public void selectByVisibleText(String text) {
        BaseLog.action(String.format("select \"%s\" in %s", text, getName()));
        new Select(getElement()).selectByVisibleText(text);
    }

    public void selectByValue(String value) {
        BaseLog.action(String.format("select value \"%s\" in %s", value, getName()));
        new Select(getElement()).selectByValue(value);
    }

    public String getSelectedText() {
        return new Select(getElement()).getFirstSelectedOption().getText();
    }

    public void switchToIframe() {
        BaseLog.action("switch to iframe " + getName());
        getDriver().switchTo().frame(getElement());
    }

    // ---------------------------------------------------------------- reads

    public String getText() {
        String text = getElement().getText();
        BaseLog.debug(String.format("text of %s = \"%s\"", getName(), text));
        return text;
    }

    public String getAttribute(String attribute) {
        return getElement().getAttribute(attribute);
    }

    public String getValue() {
        return getAttribute("value");
    }

    public boolean hasAttribute(String attribute) {
        return getAttribute(attribute) != null;
    }

    public String getCssValue(String property) {
        return getElement().getCssValue(property);
    }

    public boolean isEnabled() {
        return getElement().isEnabled();
    }

    public boolean isSelected() {
        return getElement().isSelected();
    }

    /** Displayed right now (checks for at most 0.5 s). Never throws. */
    public boolean isDisplayed() {
        return isDisplayed(QUICK_CHECK);
    }

    /** Waits up to the given seconds for the element to be displayed. Returns false instead of throwing. */
    public boolean isDisplayed(int timeoutInSeconds) {
        return isDisplayed(Duration.ofSeconds(timeoutInSeconds));
    }

    private boolean isDisplayed(Duration timeout) {
        try {
            return WaitCreator.webDriverWaiter(timeout).until(d -> {
                WebElement e = find();
                return e != null && e.isDisplayed();
            });
        } catch (TimeoutException | IndexOutOfBoundsException e) {
            return false;
        }
    }

    /** Not present or hidden right now. Never throws. */
    public boolean isNotDisplayed() {
        return isNotDisplayed(0);
    }

    /** Waits up to the given seconds for the element to disappear. Returns false if it is still visible. */
    public boolean isNotDisplayed(int timeoutInSeconds) {
        try {
            return WaitCreator.webDriverWaiter(Duration.ofSeconds(timeoutInSeconds).plus(QUICK_CHECK))
                    .until(d -> !isPresentAndVisible());
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isPresentAndVisible() {
        try {
            WebElement e = find();
            return e != null && e.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- children

    public BaseElement findBaseElement(By childBy) {
        return new BaseElement(this, childBy);
    }

    public List<BaseElement> findBaseElements(By childBy) {
        int count = getElement().findElements(childBy).size();
        List<BaseElement> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(new BaseElement(this, childBy, i).setName((name != null ? name : "element") + "[" + i + "]"));
        }
        return result;
    }

    // ---------------------------------------------------------------- waits

    public ElementWait waitLib() {
        return wait;
    }

    private void retryOnStale(Runnable action) {
        for (int attempt = 1; ; attempt++) {
            try {
                action.run();
                return;
            } catch (StaleElementReferenceException e) {
                cached = null;
                if (attempt >= 3) {
                    throw e;
                }
            }
        }
    }

    /** Explicit waits for this element. Each method has a default-timeout and a custom-wait variant. */
    public class ElementWait {

        public BaseElement waitForDisplay() {
            return waitForDisplay(WaitCreator.webDriverWaiter());
        }

        public BaseElement waitForDisplay(FluentWait<WebDriver> w) {
            BaseLog.debug("wait for display " + getName());
            w.withMessage(() -> "Element not displayed: " + BaseElement.this)
                    .until(d -> {
                        WebElement e = find();
                        return e != null && e.isDisplayed();
                    });
            return BaseElement.this;
        }

        /** Like waitForDisplay but returns quietly on timeout. */
        public BaseElement waitForDisplayNoThrowException() {
            try {
                waitForDisplay();
            } catch (TimeoutException e) {
                BaseLog.debug(getName() + " not displayed, continue");
            }
            return BaseElement.this;
        }

        public BaseElement waitForNotDisplay() {
            return waitForNotDisplay(WaitCreator.webDriverWaiter());
        }

        public BaseElement waitForNotDisplay(FluentWait<WebDriver> w) {
            BaseLog.debug("wait for not display " + getName());
            w.withMessage(() -> "Element still displayed: " + BaseElement.this)
                    .until(d -> !isPresentAndVisible());
            return BaseElement.this;
        }

        public BaseElement waitForClickable() {
            WaitCreator.webDriverWaiter()
                    .withMessage(() -> "Element not clickable: " + BaseElement.this)
                    .until(d -> {
                        WebElement e = find();
                        return e != null && e.isDisplayed() && e.isEnabled();
                    });
            return BaseElement.this;
        }

        public BaseElement waitForEnable() {
            return waitForEnable(WaitCreator.webDriverWaiter());
        }

        public BaseElement waitForEnable(FluentWait<WebDriver> w) {
            w.withMessage(() -> "Element not enabled: " + BaseElement.this)
                    .until(d -> {
                        WebElement e = find();
                        return e != null && e.isEnabled();
                    });
            return BaseElement.this;
        }

        public BaseElement waitForSelected() {
            WaitCreator.webDriverWaiter()
                    .withMessage(() -> "Element not selected: " + BaseElement.this)
                    .until(d -> {
                        WebElement e = find();
                        return e != null && e.isSelected();
                    });
            return BaseElement.this;
        }

        public BaseElement waitForElementHasAttribute(String... attributes) {
            WaitCreator.webDriverWaiter()
                    .withMessage(() -> "Element missing attributes " + String.join(", ", attributes) + ": " + BaseElement.this)
                    .until(d -> {
                        WebElement e = find();
                        if (e == null) {
                            return false;
                        }
                        for (String a : attributes) {
                            if (e.getAttribute(a) == null) {
                                return false;
                            }
                        }
                        return true;
                    });
            return BaseElement.this;
        }

        public BaseElement waitContainsText(String text) {
            return waitContainsText(WaitCreator.webDriverWaiter(), text);
        }

        public BaseElement waitContainsText(FluentWait<WebDriver> w, String text) {
            w.withMessage(() -> String.format("%s does not contain \"%s\"", BaseElement.this, text))
                    .until(d -> {
                        WebElement e = find();
                        return e != null && e.getText().contains(text);
                    });
            return BaseElement.this;
        }

        /**
         * For loading spinners: if the spinner shows up within appearSeconds, wait up to disappearSeconds
         * for it to go away. If it never shows up, carry on.
         */
        public BaseElement waitForSpinning(int appearSeconds, long disappearSeconds) {
            if (isDisplayed(appearSeconds)) {
                waitForNotDisplay(WaitCreator.webDriverWaiter(disappearSeconds));
            } else {
                BaseLog.debug("Spinner " + getName() + " did not appear");
            }
            return BaseElement.this;
        }
    }
}
