package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.demo.pages.AddRemoveElementsPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Dynamic elements")
public class AddRemoveElementsTest extends BaseTest {

    @Test
    public void addAndRemoveElements() {
        AddRemoveElementsPage page = new AddRemoveElementsPage().openPage().add(3);
        assertThat(page.count()).as("after adding 3").isEqualTo(3);

        page.deleteOne();
        assertThat(page.count()).as("after deleting 1").isEqualTo(2);
    }
}
