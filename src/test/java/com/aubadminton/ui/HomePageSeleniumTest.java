package com.aubadminton.ui;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HomePageSeleniumTest {
    private WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1365,900");
        if (Boolean.parseBoolean(System.getProperty("selenium.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void homePageOpensAndShowsMainHeading() {
        String baseUrl = System.getProperty("au.baseUrl", "http://127.0.0.1:8080");
        driver.get(baseUrl);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(browser -> browser.getTitle().contains("AU Badminton"));

        String heading = driver.findElement(By.tagName("h1")).getText();
        assertTrue(heading.contains("Đặt Sân Cầu Lông"),
                "Trang chủ phải hiển thị tiêu đề Đặt Sân Cầu Lông");
    }
}
