package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/dynamic_loading/2 - content appears after a loading bar. */
public class DynamicLoadingPage extends BasePage {

    private final BaseElement startButton = new BaseElement(By.cssSelector("#start button")).setName("Start button");
    private final BaseElement loadingBar = new BaseElement(By.id("loading")).setName("Loading bar");
    private final BaseElement finishText = new BaseElement(By.cssSelector("#finish h4")).setName("Finish text");

    @Step("Open dynamic loading example {example}")
    public DynamicLoadingPage openExample(int example) {
        open("/dynamic_loading/" + example);
        return this;
    }

    @Step("Click Start and wait for loading to finish")
    public DynamicLoadingPage startAndWait() {
        startButton.click();
        loadingBar.waitLib().waitForSpinning(3, 30);
        return this;
    }

    public String getFinishText() {
        return finishText.waitLib().waitForDisplay().getText();
    }
}
