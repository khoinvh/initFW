package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import com.basefw.utils.WindowHelper;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/windows - a link that opens a new tab. */
public class MultipleWindowsPage extends BasePage {

    private final BaseElement clickHereLink = new BaseElement(By.linkText("Click Here")).setName("Click Here link");
    private final BaseElement heading = new BaseElement(By.tagName("h3")).setName("Heading");

    @Step("Open multiple windows page")
    public MultipleWindowsPage openPage() {
        open("/windows");
        return this;
    }

    /** Clicks the link, switches to the new tab and returns the original tab's handle. */
    @Step("Open new window")
    public String openNewWindow() {
        return WindowHelper.switchToNewWindow(clickHereLink::click);
    }

    public String getHeading() {
        return heading.getText();
    }
}
