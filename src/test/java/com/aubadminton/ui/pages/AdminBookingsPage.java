package com.aubadminton.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho admin/bookings.html (Quản lý đặt sân). */
public class AdminBookingsPage {
    private static final By ROWS = By.cssSelector("#bookingTbody tr");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public AdminBookingsPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public AdminBookingsPage open() {
        driver.get(baseUrl + "/admin/bookings.html");
        wait.until(d -> !d.findElements(ROWS).isEmpty());
        return this;
    }

    /** Hàng của lịch có mã #BK-xxxxx, hoặc null nếu không có. */
    public WebElement rowOf(String bookingCode) {
        List<WebElement> rows = driver.findElements(
                By.xpath("//tbody[@id='bookingTbody']/tr[.//strong[normalize-space(.)='" + bookingCode + "']]"));
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Chữ trạng thái trong hàng: "Chờ Duyệt", "Xác Nhận" hoặc "Đã Hủy". */
    public String statusOf(String bookingCode) {
        // Dùng textContent và gộp khoảng trắng: cột hẹp làm chữ xuống dòng ("Chờ\nDuyệt").
        return rowOf(bookingCode).findElement(By.cssSelector(".badge-status")).getAttribute("textContent")
                .replaceAll("\\s+", " ").trim();
    }

    public boolean hasButton(String bookingCode, String cssClass) {
        return !rowOf(bookingCode).findElements(By.cssSelector("button." + cssClass)).isEmpty();
    }

    public void clickApprove(String bookingCode) {
        Ui.click(driver, rowOf(bookingCode).findElement(By.cssSelector("button.btn-confirm")));
    }
}
