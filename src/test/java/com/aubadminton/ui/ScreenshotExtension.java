package com.aubadminton.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Chụp màn hình trình duyệt ngay khi mỗi test kết thúc (trước khi đóng Chrome) làm bằng chứng.
 * Ảnh lưu ở {@code target/selenium-screenshots/<Lớp>_<phương thức>_PASS|FAIL.png}.
 */
public class ScreenshotExtension implements AfterTestExecutionCallback {
    private static final Path OUTPUT_DIR = Path.of("target", "selenium-screenshots");

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Object instance = context.getTestInstance().orElse(null);
        if (!(instance instanceof BaseSeleniumTest test)) return;
        WebDriver driver = test.driver();
        if (driver == null) return;
        String result = context.getExecutionException().isPresent() ? "FAIL" : "PASS";
        String method = context.getRequiredTestMethod().getName();
        if (context.getRequiredTestMethod().getParameterCount() > 0) { // test tham số hóa: thêm tên lần chạy
            method += "_" + context.getDisplayName().replaceAll("[^\\p{L}\\p{N}]+", "-");
        }
        String name = context.getRequiredTestClass().getSimpleName() + "_" + method + "_" + result + ".png";
        try {
            try {
                driver.switchTo().alert().accept(); // alert đang mở sẽ chặn việc chụp ảnh
            } catch (Exception ignored) {
                // không có alert
            }
            Files.createDirectories(OUTPUT_DIR);
            Path shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(shot, OUTPUT_DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[Selenium] Không chụp được màn hình " + name + ": " + e.getMessage());
        }
    }
}
