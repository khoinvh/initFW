package com.demo.generated;

import com.basefw.core.BaseElement;
import com.basefw.utils.AlertHelper;
import com.basefw.utils.FileHelper;
import com.basefw.utils.WaitCreator;
import com.demo.pages.AddRemoveElementsPage;
import com.demo.pages.AlertsPage;
import com.demo.pages.CheckboxesPage;
import com.demo.pages.DropdownPage;
import com.demo.pages.DynamicLoadingPage;
import com.demo.pages.LoginPage;
import com.demo.pages.UploadPage;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Building blocks for the generated sample tests (see scripts/generate_sample_tests.py).
 * Each scenario is a real check on the demo site; {@code fail = true} makes it expect a wrong value,
 * so it fails like a real bug would.
 */
final class Scenarios {

    private Scenarios() {
    }

    static void login(boolean fail) {
        String heading = new LoginPage().openPage().loginAs("tomsmith", "SuperSecretPassword!").getHeading();
        assertThat(heading).as("Heading after login").contains(fail ? "Admin Area" : "Secure Area");
    }

    static void invalidLogin(String username, boolean fail) {
        String message = new LoginPage().openPage().submitCredentials(username, "wrong-password").getFlashMessage();
        assertThat(message).as("Error message").contains(fail ? "Your password is invalid!" : "Your username is invalid!");
    }

    static void checkboxes(boolean fail) {
        CheckboxesPage page = new CheckboxesPage().openPage().toggle(1);
        assertThat(page.isChecked(1)).as("Checkbox 1 after toggle").isEqualTo(!fail);
    }

    static void dropdown(String option, boolean fail) {
        String selected = new DropdownPage().openPage().select(option).getSelected();
        assertThat(selected).as("Selected option").isEqualTo(fail ? "Option 3" : option);
    }

    static void addRemove(int count, boolean fail) {
        AddRemoveElementsPage page = new AddRemoveElementsPage().openPage().add(count);
        assertThat(page.count()).as("Elements added").isEqualTo(fail ? count + 1 : count);
    }

    static void dynamicLoading(int example, boolean fail) {
        String text = new DynamicLoadingPage().openExample(example).startAndWait().getFinishText();
        assertThat(text).as("Text after loading").isEqualTo(fail ? "Hello Moon!" : "Hello World!");
    }

    static void upload(boolean fail) {
        String name = new UploadPage().openPage().upload(FileHelper.testFile("sample-upload.txt")).getUploadedFileName();
        assertThat(name).as("Uploaded file").isEqualTo(fail ? "other-file.txt" : "sample-upload.txt");
    }

    static void alert(boolean fail) {
        AlertsPage page = new AlertsPage().openPage();
        page.clickAlert();
        AlertHelper.accept();
        assertThat(page.getResult()).as("Result").isEqualTo(fail ? "You clicked: Cancel" : "You successfully clicked an alert");
    }

    /** A locator that no longer matches (e.g. the UI changed): ends as "broken" in Allure, not "failed". */
    static void changedLocator() {
        new LoginPage().openPage();
        new BaseElement(By.id("remember-me")).setName("Remember me checkbox")
                .waitLib().waitForDisplay(WaitCreator.webDriverWaiter(5));
    }

    /** Stands in for the rest of a longer flow, so the tests have different durations. */
    static void work(int seconds) {
        Allure.step("Rest of the flow (simulated, " + seconds + "s)", () -> Thread.sleep(seconds * 1000L));
    }
}
