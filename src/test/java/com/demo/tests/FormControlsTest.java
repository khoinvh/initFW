package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.demo.pages.CheckboxesPage;
import com.demo.pages.DropdownPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Form controls")
public class FormControlsTest extends BaseTest {

    @Test
    public void checkboxesCanBeToggled() {
        CheckboxesPage page = new CheckboxesPage().openPage();
        assertThat(page.isChecked(1)).as("checkbox 1 at start").isFalse();
        assertThat(page.isChecked(2)).as("checkbox 2 at start").isTrue();

        page.toggle(1).toggle(2);

        assertThat(page.isChecked(1)).as("checkbox 1 after toggle").isTrue();
        assertThat(page.isChecked(2)).as("checkbox 2 after toggle").isFalse();
    }

    @Test
    public void dropdownSelectsOption() {
        DropdownPage page = new DropdownPage().openPage().select("Option 2");
        assertThat(page.getSelected()).isEqualTo("Option 2");
    }
}
