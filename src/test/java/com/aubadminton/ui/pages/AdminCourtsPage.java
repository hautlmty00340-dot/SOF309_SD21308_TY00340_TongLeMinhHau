package com.aubadminton.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho admin/courts.html (Quản lý sân). */
public class AdminCourtsPage {
    private static final By ROWS = By.cssSelector("#courtTbody tr");
    private static final By NOTICE = By.id("courtNotice");
    private static final By DIALOG = By.id("courtDialog");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public AdminCourtsPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public AdminCourtsPage open() {
        driver.get(baseUrl + "/admin/courts.html");
        wait.until(d -> !d.findElements(ROWS).isEmpty());
        return this;
    }

    /** Hàng của sân có tên chính xác {@code name}, hoặc null nếu không có. */
    public WebElement rowOf(String name) {
        List<WebElement> rows = driver.findElements(
                By.xpath("//tbody[@id='courtTbody']/tr[.//td[3]/div[1][normalize-space(.)='" + name + "']]"));
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void clickAdd() {
        Ui.click(driver, driver.findElement(By.id("addCourtButton")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG));
    }

    public void clickEdit(String name) {
        Ui.click(driver, rowOf(name).findElement(By.cssSelector("button[data-court-action='edit']")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG));
    }

    public void clickDelete(String name) {
        Ui.click(driver, rowOf(name).findElement(By.cssSelector("button[data-court-action='delete']")));
    }

    /** Điền form trong hộp thoại; iotValue: "0" tắt, "1" bật thủ công, "2" tự động. */
    public void fillForm(String name, String type, long price, String iotValue) {
        WebElement nameInput = driver.findElement(By.id("courtName"));
        nameInput.clear();
        nameInput.sendKeys(name);
        new Select(driver.findElement(By.id("courtType"))).selectByValue(type);
        WebElement priceInput = driver.findElement(By.id("courtPrice"));
        priceInput.clear();
        priceInput.sendKeys(String.valueOf(price));
        new Select(driver.findElement(By.id("courtIot"))).selectByValue(iotValue);
    }

    public String iotValueInForm() {
        return new Select(driver.findElement(By.id("courtIot"))).getFirstSelectedOption().getAttribute("value");
    }

    public void save() {
        Ui.click(driver, driver.findElement(By.id("courtSave")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG));
    }

    public void closeDialog() {
        Ui.click(driver, driver.findElement(By.cssSelector("#courtDialog button.court-close")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG));
    }

    public String waitForNotice(String expected) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(NOTICE, expected));
        return driver.findElement(NOTICE).getText();
    }
}
