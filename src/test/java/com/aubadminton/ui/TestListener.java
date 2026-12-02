package com.aubadminton.ui;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tu dong chup anh man hinh khi mot UI test fail, luu vao thu muc screenshots/
 * o goc repo. Duoc khai bao trong testng.xml (<listeners>) cho ca suite.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = BaseUiTest.currentDriver();
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }
        try {
            Path screenshotsDir = Path.of("screenshots");
            Files.createDirectories(screenshotsDir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = result.getTestClass().getRealClass().getSimpleName()
                    + "_" + result.getMethod().getMethodName()
                    + "_" + System.currentTimeMillis() + ".png";
            Files.copy(src.toPath(), screenshotsDir.resolve(fileName));
        } catch (IOException e) {
            System.err.println("Khong the luu anh chup man hinh khi test fail: " + e.getMessage());
        }
    }
}
