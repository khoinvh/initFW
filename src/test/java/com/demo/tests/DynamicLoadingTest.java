package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.demo.pages.DynamicLoadingPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Waits")
public class DynamicLoadingTest extends BaseTest {

    @Test
    @Description("Content rendered after a loading bar is found without Thread.sleep")
    public void contentAppearsAfterLoading() {
        String text = new DynamicLoadingPage().openExample(2).startAndWait().getFinishText();
        assertThat(text).isEqualTo("Hello World!");
    }
}
