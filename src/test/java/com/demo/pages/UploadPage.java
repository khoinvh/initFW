package com.demo.pages;

import com.basefw.core.BaseElement;
import com.basefw.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.nio.file.Path;

/** https://the-internet.herokuapp.com/upload */
public class UploadPage extends BasePage {

    private final BaseElement fileInput = new BaseElement(By.id("file-upload")).setName("File input");
    private final BaseElement uploadButton = new BaseElement(By.id("file-submit")).setName("Upload button");
    private final BaseElement uploadedFiles = new BaseElement(By.id("uploaded-files")).setName("Uploaded file name");

    @Step("Open upload page")
    public UploadPage openPage() {
        open("/upload");
        uploadButton.waitLib().waitForDisplay();
        return this;
    }

    @Step("Upload {file}")
    public UploadPage upload(Path file) {
        fileInput.uploadFile(file);
        uploadButton.click();
        return this;
    }

    public String getUploadedFileName() {
        return uploadedFiles.waitLib().waitForDisplay().getText().trim();
    }
}
