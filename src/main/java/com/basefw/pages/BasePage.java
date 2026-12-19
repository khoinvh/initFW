package com.basefw.pages;

import com.basefw.config.Configuration;
import com.basefw.driver.DriverManager;
import com.basefw.utils.BaseLog;
import com.basefw.utils.JsHelper;
import com.basefw.utils.WaitCreator;
import org.openqa.selenium.WebDriver;

/**
 * Parent of every page object. A page declares its elements as BaseElement fields and exposes
 * user-level actions (login, addToCart...) that return the next page.
 */
public abstract class BasePage {

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    /** Opens a path relative to base.url, e.g. open("/login"). A full http(s) URL is used as is. */
    protected void open(String pathOrUrl) {
        String url = pathOrUrl.startsWith("http") ? pathOrUrl : joinUrl(Configuration.baseUrl(), pathOrUrl);
        BaseLog.action("open " + url);
        getDriver().get(url);
        waitForPageLoad();
    }

    public String getTitle() {
        return getDriver().getTitle();
    }

    public String getCurrentUrl() {
        return getDriver().getCurrentUrl();
    }

    public void refresh() {
        getDriver().navigate().refresh();
        waitForPageLoad();
    }

    public void back() {
        getDriver().navigate().back();
        waitForPageLoad();
    }

    protected void waitForPageLoad() {
        WaitCreator.webDriverWaiter(Configuration.pageLoadSeconds())
                .withMessage(() -> "Page did not finish loading: " + getDriver().getCurrentUrl())
                .until(d -> JsHelper.isPageLoaded());
    }

    /** Override to wait for an element that proves the page is ready, and return this. */
    public BasePage waitUntilLoaded() {
        waitForPageLoad();
        return this;
    }

    private static String joinUrl(String base, String path) {
        if (base == null) {
            throw new IllegalStateException("base.url is not set in config.properties or -Dbase.url");
        }
        String b = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String p = path.startsWith("/") ? path : "/" + path;
        return b + p;
    }
}
