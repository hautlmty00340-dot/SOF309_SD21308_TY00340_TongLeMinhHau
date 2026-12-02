package com.aubadminton.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho booking-history.html (lịch sử đặt sân của user). */
public class BookingHistoryPage {
    private static final By CARD = By.cssSelector("#bookingList .history-card");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public BookingHistoryPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Mở trang khi đã đăng nhập và chờ danh sách tải xong. */
    public BookingHistoryPage open() {
        driver.get(baseUrl + "/booking-history.html");
        return waitLoaded();
    }

    public BookingHistoryPage waitLoaded() {
        wait.until(d -> !d.findElement(By.id("bookingList")).getText().contains("Đang tải"));
        return this;
    }

    public List<WebElement> cards() {
        return driver.findElements(CARD);
    }

    /** Thẻ lịch đặt có mã #BK-xxxxx tương ứng, hoặc null nếu không có. */
    public WebElement cardWithCode(String bookingCode) {
        return cards().stream().filter(c -> c.getText().contains(bookingCode)).findFirst().orElse(null);
    }

    public String stat(String id) {
        return driver.findElement(By.id(id)).getText();
    }

    public void clickCancel(WebElement card) {
        Ui.click(driver, card.findElement(By.cssSelector("button.btn-action.cancel")));
    }
}
