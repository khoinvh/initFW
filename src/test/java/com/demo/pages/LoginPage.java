package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** https://the-internet.herokuapp.com/login */
public class LoginPage extends BasePage {

    private final BaseElement usernameInput = new BaseElement(By.id("username")).setName("Username");
    private final BaseElement passwordInput = new BaseElement(By.id("password")).setName("Password");
    private final BaseElement loginButton = new BaseElement(By.cssSelector("button[type='submit']")).setName("Login button");
    private final BaseElement flashMessage = new BaseElement(By.id("flash")).setName("Flash message");

    @Step("Open login page")
    public LoginPage openPage() {
        open("/login");
        usernameInput.waitLib().waitForDisplay();
        return this;
    }

    @Step("Log in as {username}")
    public SecureAreaPage loginAs(String username, String password) {
        submitCredentials(username, password);
        return new SecureAreaPage().waitUntilLoaded();
    }

    @Step("Submit credentials {username} / {password}")
    public LoginPage submitCredentials(String username, String password) {
        usernameInput.setText(username);
        passwordInput.setText(password);
        loginButton.click();
        return this;
    }

    public String getFlashMessage() {
        return flashMessage.waitLib().waitForDisplay().getText();
    }
}
