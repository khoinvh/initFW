package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** Page shown after a successful login. */
public class SecureAreaPage extends BasePage {

    private final BaseElement heading = new BaseElement(By.cssSelector("div.example h2")).setName("Heading");
    private final BaseElement flashMessage = new BaseElement(By.id("flash")).setName("Flash message");
    private final BaseElement logoutButton = new BaseElement(By.cssSelector("a[href='/logout']")).setName("Logout button");

    @Override
    public SecureAreaPage waitUntilLoaded() {
        logoutButton.waitLib().waitForDisplay();
        return this;
    }

    public String getHeading() {
        return heading.getText();
    }

    public String getFlashMessage() {
        return flashMessage.getText();
    }

    @Step("Log out")
    public LoginPage logout() {
        logoutButton.click();
        // wait until we have left this page, otherwise the old flash message can still be read
        logoutButton.waitLib().waitForNotDisplay();
        return new LoginPage();
    }
}
