package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/dropdown */
public class DropdownPage extends BasePage {

    private final BaseElement dropdown = new BaseElement(By.id("dropdown")).setName("Dropdown");

    @Step("Open dropdown page")
    public DropdownPage openPage() {
        open("/dropdown");
        dropdown.waitLib().waitForDisplay();
        return this;
    }

    @Step("Select {text}")
    public DropdownPage select(String text) {
        dropdown.selectByVisibleText(text);
        return this;
    }

    public String getSelected() {
        return dropdown.getSelectedText();
    }
}
