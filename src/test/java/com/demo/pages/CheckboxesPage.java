package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;

/** https://the-internet.herokuapp.com/checkboxes */
public class CheckboxesPage extends BasePage {

    private BaseElement checkbox(int number) {
        return new BaseElement("(//form[@id='checkboxes']/input)[" + number + "]").setName("Checkbox " + number);
    }

    @Step("Open checkboxes page")
    public CheckboxesPage openPage() {
        open("/checkboxes");
        checkbox(1).waitLib().waitForDisplay();
        return this;
    }

    @Step("Toggle checkbox {number}")
    public CheckboxesPage toggle(int number) {
        checkbox(number).click();
        return this;
    }

    public boolean isChecked(int number) {
        return checkbox(number).isSelected();
    }
}
