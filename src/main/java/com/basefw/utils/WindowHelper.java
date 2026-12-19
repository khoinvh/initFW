package com.basefw.utils;

import com.basefw.core.BaseElement;
import com.basefw.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Tabs, popup windows and iframes.
 *
 * Typical use - a click opens a new tab:
 * <pre>
 *   String main = WindowHelper.switchToNewWindow(() -> link.click());
 *   ... work in the new tab ...
 *   WindowHelper.closeCurrentAndSwitchTo(main);
 * </pre>
 * or in one call: {@code String title = WindowHelper.inNewWindow(() -> link.click(), page::getTitle);}
 */
public final class WindowHelper {

    private WindowHelper() {
    }

    private static WebDriver driver() {
        return DriverManager.getDriver();
    }

    public static String currentHandle() {
        return driver().getWindowHandle();
    }

    public static int windowCount() {
        return driver().getWindowHandles().size();
    }

    /**
     * Runs the action that opens a tab/popup, waits for the new window and switches to it.
     * Returns the handle of the original window so you can come back.
     */
    public static String switchToNewWindow(Runnable openAction) {
        WebDriver d = driver();
        String original = d.getWindowHandle();
        Set<String> before = new HashSet<>(d.getWindowHandles());
        openAction.run();
        String newHandle = WaitCreator.webDriverWaiter()
                .withMessage(() -> "No new window/tab opened")
                .until(drv -> {
                    Set<String> now = new HashSet<>(drv.getWindowHandles());
                    now.removeAll(before);
                    return now.isEmpty() ? null : now.iterator().next();
                });
        d.switchTo().window(newHandle);
        BaseLog.action("switched to new window: " + safeTitle());
        return original;
    }

    /**
     * Opens a new window with openAction, runs work inside it, closes it and returns to the original window,
     * even if work fails.
     */
    public static <T> T inNewWindow(Runnable openAction, Supplier<T> work) {
        String original = switchToNewWindow(openAction);
        try {
            return work.get();
        } finally {
            closeCurrentAndSwitchTo(original);
        }
    }

    public static void switchToWindow(String handle) {
        driver().switchTo().window(handle);
        BaseLog.action("switched to window: " + safeTitle());
    }

    /** Switches to the first window whose title contains the text. */
    public static void switchToWindowByTitle(String titlePart) {
        switchToWindowMatching(d -> d.getTitle().contains(titlePart), "title contains \"" + titlePart + "\"");
    }

    /** Switches to the first window whose URL contains the text. */
    public static void switchToWindowByUrl(String urlPart) {
        switchToWindowMatching(d -> d.getCurrentUrl().contains(urlPart), "url contains \"" + urlPart + "\"");
    }

    private static void switchToWindowMatching(Predicate<WebDriver> match, String description) {
        WaitCreator.webDriverWaiter()
                .withMessage(() -> "No window where " + description)
                .until(d -> {
                    String start = d.getWindowHandle();
                    for (String h : d.getWindowHandles()) {
                        d.switchTo().window(h);
                        if (match.test(d)) {
                            return true;
                        }
                    }
                    d.switchTo().window(start);
                    return false;
                });
        BaseLog.action("switched to window where " + description);
    }

    /** Closes the current tab and goes back to the given window. */
    public static void closeCurrentAndSwitchTo(String handle) {
        BaseLog.action("close window: " + safeTitle());
        driver().close();
        driver().switchTo().window(handle);
    }

    /** Opens an empty tab (or window) and switches to it. Returns the original handle. */
    public static String openNewTab(String url) {
        String original = currentHandle();
        driver().switchTo().newWindow(WindowType.TAB);
        if (url != null) {
            driver().get(url);
        }
        BaseLog.action("opened new tab " + (url != null ? url : ""));
        return original;
    }

    // ---------------------------------------------------------------- iframes

    public static void switchToFrame(BaseElement frame) {
        frame.switchToIframe();
    }

    public static void switchToFrame(String nameOrId) {
        BaseLog.action("switch to iframe " + nameOrId);
        WaitCreator.webDriverWaiter()
                .ignoring(org.openqa.selenium.NoSuchFrameException.class)
                .until(d -> {
                    d.switchTo().frame(nameOrId);
                    return true;
                });
    }

    public static void switchToParentFrame() {
        driver().switchTo().parentFrame();
    }

    /** Leaves all iframes and goes back to the main page. */
    public static void switchToDefaultContent() {
        driver().switchTo().defaultContent();
    }

    private static String safeTitle() {
        try {
            return driver().getTitle();
        } catch (RuntimeException e) {
            return "?";
        }
    }
}
