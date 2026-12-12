package com.aubadminton.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Page Object cho court-detail.html (form dat san). Khung gio duoc chon qua
 * mot trong cac "time-slot" goi y co san tren trang (onclick="setTimeSlot(...)"),
 * tranh phai go truc tiep vao input type=time (xu ly khac nhau giua cac driver).
 */
public class CourtDetailPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By bookingForm = By.id("bookingForm");
    private final By bookDateInput = By.id("bookDate");
    private final By quickSlot0600 = By.xpath("//div[contains(@class,'time-slot') and normalize-space(text())='06:00']");
    private final By submitButton = By.cssSelector("#bookingForm button[type='submit']");
    private final By bookingSuccessTitle = By.xpath("//h3[contains(text(),'Đặt Sân Thành Công')]");

    public CourtDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CourtDetailPage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookingForm));
        return this;
    }

    /** Dat san vao mot ngay trong tuong lai (daysFromNow) voi khung gio goi y 06:00-07:30. */
    public void bookDaysFromNow(int daysFromNow) {
        String futureDate = LocalDate.now().plusDays(daysFromNow).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        WebElement dateField = wait.until(ExpectedConditions.visibilityOfElementLocated(bookDateInput));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change'));",
                dateField, futureDate);
        wait.until(ExpectedConditions.elementToBeClickable(quickSlot0600)).click();
        WebElement submit = wait.until(ExpectedConditions.visibilityOfElementLocated(submitButton));
        // style.css dat scroll-behavior:smooth toan trang; ep behavior:'instant' de cuon xong
        // ngay truoc khi bam, tranh ElementClickInterceptedException (xem RegisterPage.register).
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', behavior:'instant'});", submit);
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public boolean isBookingSuccessShown() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(bookingSuccessTitle)).isDisplayed();
    }
}
