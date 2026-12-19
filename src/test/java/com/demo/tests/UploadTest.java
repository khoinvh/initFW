package com.demo.tests;

import com.basefw.tests.BaseTest;
import com.basefw.utils.FileHelper;
import com.demo.pages.UploadPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("File upload")
public class UploadTest extends BaseTest {

    @Test
    public void uploadFileFromTestResources() {
        UploadPage page = new UploadPage().openPage().upload(FileHelper.testFile("sample-upload.txt"));
        assertThat(page.getUploadedFileName()).isEqualTo("sample-upload.txt");
    }

    @Test
    public void uploadGeneratedFile() {
        Path file = FileHelper.createTempFile("report-" + System.nanoTime() + ".csv", "id,name\n1,Alice\n");
        UploadPage page = new UploadPage().openPage().upload(file);
        assertThat(page.getUploadedFileName()).isEqualTo(file.getFileName().toString());
    }
}
