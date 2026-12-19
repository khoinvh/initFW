package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.basefw.utils.BaseLog;
import com.demo.pages.LoginPage;
import com.demo.pages.SecureAreaPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Login")
public class LoginTest extends BaseTest {

    private static final String USER = "tomsmith";
    private static final String PASSWORD = "SuperSecretPassword!";

    @Test(groups = "smoke")
    @Description("A valid user can log in and log out")
    public void validUserCanLoginAndLogout() {
        SecureAreaPage secureArea = new LoginPage().openPage().loginAs(USER, PASSWORD);

        BaseLog.check("Secure area is shown with a success message");
        assertThat(secureArea.getHeading()).contains("Secure Area");
        assertThat(secureArea.getFlashMessage()).contains("You logged into a secure area!");

        LoginPage loginPage = secureArea.logout();
        assertThat(loginPage.getFlashMessage()).contains("You logged out of the secure area!");
    }

    @DataProvider(name = "invalidCredentials", parallel = true)
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"wronguser", PASSWORD, "Your username is invalid!"},
                {USER, "wrongpassword", "Your password is invalid!"},
                {"", "", "Your username is invalid!"},
        };
    }

    @Test(dataProvider = "invalidCredentials")
    @Description("Invalid credentials show the right error")
    public void invalidLoginShowsError(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage().openPage().submitCredentials(username, password);

        BaseLog.check("Error message: " + expectedError);
        assertThat(loginPage.getFlashMessage()).contains(expectedError);
        assertThat(loginPage.getCurrentUrl()).endsWith("/login");
    }
}
