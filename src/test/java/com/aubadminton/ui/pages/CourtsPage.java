package com.aubadminton.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho courts.html (danh sách sân). */
public class CourtsPage {
    private static final By CARD = By.cssSelector("#customerCourtsList .court-card");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public CourtsPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CourtsPage open() {
        driver.get(baseUrl + "/courts.html");
        wait.until(d -> !d.findElements(CARD).isEmpty());
        return this;
    }

    public List<WebElement> cards() {
        return driver.findElements(CARD);
    }

    public List<String> courtNames() {
        return cards().stream().map(c -> c.findElement(By.className("court-title")).getText()).toList();
    }

    public String priceOf(WebElement card) {
        return card.findElement(By.className("court-price")).getText();
    }

    public WebElement bookButtonOf(WebElement card) {
        return card.findElement(By.linkText("Đặt Sân Ngay"));
    }
}
