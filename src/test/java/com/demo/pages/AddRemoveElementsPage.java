package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/add_remove_elements/ */
public class AddRemoveElementsPage extends BasePage {

    private final BaseElement addButton = new BaseElement("//button[text()='Add Element']").setName("Add Element");
    private final BaseElement elements = new BaseElement(By.id("elements")).setName("Elements area");

    @Step("Open add/remove elements page")
    public AddRemoveElementsPage openPage() {
        open("/add_remove_elements/");
        addButton.waitLib().waitForDisplay();
        return this;
    }

    @Step("Add {times} element(s)")
    public AddRemoveElementsPage add(int times) {
        for (int i = 0; i < times; i++) {
            addButton.click();
        }
        return this;
    }

    @Step("Delete one element")
    public AddRemoveElementsPage deleteOne() {
        new BaseElement(elements, By.cssSelector("button.added-manually")).click();
        return this;
    }

    public int count() {
        return elements.findBaseElements(By.cssSelector("button.added-manually")).size();
    }
}
