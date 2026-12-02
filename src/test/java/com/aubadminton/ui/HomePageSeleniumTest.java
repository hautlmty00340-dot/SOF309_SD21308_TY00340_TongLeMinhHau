package com.aubadminton.ui;

import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.Ui;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-ENV — Môi trường & trang chủ")
class HomePageSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("W1-ENV-02: Trang chủ hiển thị tiêu đề và tải đủ CSS/JS")
    void homePageOpensAndShowsMainHeading() {
        open("/");
        wait.until(browser -> browser.getTitle().contains("AU Badminton"));

        // Tiêu đề có hiệu ứng fade-in (ban đầu opacity 0, Selenium coi là chưa hiển thị) nên phải chờ.
        wait.until(d -> d.findElement(By.tagName("h1")).getText().contains("Đặt Sân Cầu Lông"));
        assertTrue(driver.findElement(By.tagName("h1")).isDisplayed(), "Trang chủ phải hiển thị tiêu đề Đặt Sân Cầu Lông");

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Object failedCss = js.executeScript(
                "return [...document.styleSheets].filter(s => { try { return s.cssRules.length === 0; } "
                        + "catch (e) { return false; } }).map(s => s.href);");
        assertEquals(0, ((java.util.List<?>) failedCss).size(), "Có file CSS không tải được: " + failedCss);
        assertEquals(Boolean.TRUE, js.executeScript("return typeof bootstrap !== 'undefined';"),
                "bootstrap.bundle.min.js phải được tải");
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript("return !!window.AU;")));
    }

    @Test
    @DisplayName("W1-ENV-03: Trang chủ hiện số sân hoạt động và nút Xem Danh Sách Sân dẫn tới courts.html")
    void homePageLoadsCourtCountAndLinksToCourts() {
        open("/index.html");
        wait.until(d -> d.findElement(By.id("activeCourtCount")).getText().matches("\\d+"));
        int shownCount = Integer.parseInt(driver.findElement(By.id("activeCourtCount")).getText());

        // Nút nằm trong khối có hiệu ứng fade-in: tìm theo DOM rồi chờ tới khi bấm được.
        By viewCourts = By.xpath("//a[contains(normalize-space(.), 'Xem Danh Sách Sân')]");
        Ui.click(driver, wait.until(ExpectedConditions.elementToBeClickable(viewCourts)));
        wait.until(d -> d.getCurrentUrl().contains("courts.html"));

        int cardCount = new CourtsPage(driver, BASE_URL).waitLoaded().cards().size();
        assertEquals(cardCount, shownCount, "Số sân ở trang chủ phải bằng số sân trong Danh Sách Sân");
    }
}
