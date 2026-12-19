package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/javascript_alerts */
public class AlertsPage extends BasePage {

    private final BaseElement jsAlertButton = new BaseElement(By.xpath("//button[text()='Click for JS Alert']")).setName("JS Alert button");
    private final BaseElement jsConfirmButton = new BaseElement(By.xpath("//button[text()='Click for JS Confirm']")).setName("JS Confirm button");
    private final BaseElement jsPromptButton = new BaseElement(By.xpath("//button[text()='Click for JS Prompt']")).setName("JS Prompt button");
    private final BaseElement result = new BaseElement(By.id("result")).setName("Result");

    @Step("Open JavaScript alerts page")
    public AlertsPage openPage() {
        open("/javascript_alerts");
        return this;
    }

    public void clickAlert() {
        jsAlertButton.click();
    }

    public void clickConfirm() {
        jsConfirmButton.click();
    }

    public void clickPrompt() {
        jsPromptButton.click();
    }

    public String getResult() {
        return result.getText();
    }
}
