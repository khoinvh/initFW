package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.basefw.utils.AlertHelper;
import com.basefw.utils.WindowHelper;
import com.demo.pages.AlertsPage;
import com.demo.pages.MultipleWindowsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Windows and alerts")
public class WindowsAndAlertsTest extends BaseTest {

    @Test
    @Description("A link opens a new tab: switch to it, check it, close it, come back")
    public void newTabOpensAndClosesCleanly() {
        MultipleWindowsPage page = new MultipleWindowsPage().openPage();

        String mainWindow = page.openNewWindow();
        assertThat(WindowHelper.windowCount()).isEqualTo(2);
        assertThat(page.getTitle()).isEqualTo("New Window");
        assertThat(page.getHeading()).isEqualTo("New Window");

        WindowHelper.closeCurrentAndSwitchTo(mainWindow);
        assertThat(WindowHelper.windowCount()).isEqualTo(1);
        assertThat(page.getHeading()).isEqualTo("Opening a new window");
    }

    @Test
    @Description("Accept, dismiss and type into JavaScript dialogs")
    public void javascriptDialogs() {
        AlertsPage page = new AlertsPage().openPage();

        page.clickAlert();
        assertThat(AlertHelper.accept()).isEqualTo("I am a JS Alert");
        assertThat(page.getResult()).isEqualTo("You successfully clicked an alert");

        page.clickConfirm();
        AlertHelper.dismiss();
        assertThat(page.getResult()).isEqualTo("You clicked: Cancel");

        page.clickPrompt();
        AlertHelper.sendTextAndAccept("hello");
        assertThat(page.getResult()).isEqualTo("You entered: hello");
    }
}
