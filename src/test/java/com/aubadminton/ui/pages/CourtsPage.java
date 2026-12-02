package com.aubadminton.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Page Object cho courts.html (danh sach san, nap bang fetch('/api/courts')). */
public class CourtsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By courtCards = By.cssSelector("#customerCourtsList .court-card");
    private final By bookNowLinks = By.cssSelector("#customerCourtsList .court-card a.btn-au-primary");

    public CourtsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CourtsPage open(String baseUrl) {
        driver.get(baseUrl + "/courts.html");
        wait.until(d -> !d.findElements(courtCards).isEmpty());
        return this;
    }

    public int countCourtCards() {
        return driver.findElements(courtCards).size();
    }

    /** Bam vao sân dau tien trong danh sach de chuyen sang court-detail.html. */
    public void openFirstCourtDetail() {
        List<WebElement> links = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(bookNowLinks));
        wait.until(ExpectedConditions.elementToBeClickable(links.get(0))).click();
    }
}
