package com.aubadminton.ui.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho signup.html. */
public class SignupPage {
    private static final By FULLNAME = By.id("fullname");
    private static final By USERNAME = By.id("username");
    private static final By COUNTRY = By.id("countryCode");
    private static final By PHONE = By.id("phone");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM = By.id("confirmPassword");
    private static final By SUBMIT = By.id("signupBtn");
    private static final By GLOBAL_MESSAGE = By.id("signup-msg-global");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public SignupPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public SignupPage open() {
        driver.get(baseUrl + "/signup.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(FULLNAME));
        return this;
    }

    /** Điền form; phone là phần số sau mã quốc gia +84 (ví dụ 912345678). */
    public SignupPage fill(String fullname, String username, String phone, String password, String confirm) {
        type(FULLNAME, fullname);
        type(USERNAME, username);
        new Select(driver.findElement(COUNTRY)).selectByValue("VN");
        type(PHONE, phone);
        type(PASSWORD, password);
        type(CONFIRM, confirm);
        return this;
    }

    public void submit() {
        Ui.click(driver, driver.findElement(SUBMIT));
    }

    /**
     * Thông báo thành công chỉ hiện khoảng 1,5 giây rồi trang tự chuyển sang login.html, máy chậm có thể
     * bỏ lỡ. Hàm này cài bộ theo dõi lưu nội dung thông báo vào sessionStorage (còn giữ sau khi chuyển trang).
     */
    public SignupPage recordMessages() {
        ((JavascriptExecutor) driver).executeScript(
                "sessionStorage.removeItem('selSignupMsg');"
                        + "new MutationObserver(() => { const m = document.getElementById('signup-msg-global');"
                        + "  if (m && m.textContent) sessionStorage.setItem('selSignupMsg', m.textContent); })"
                        + ".observe(document.body, {childList: true, subtree: true, characterData: true});");
        return this;
    }

    /** Nội dung thông báo đã ghi lại bởi {@link #recordMessages()} (đọc được cả sau khi chuyển trang). */
    public String recordedMessage() {
        Object text = ((JavascriptExecutor) driver).executeScript("return sessionStorage.getItem('selSignupMsg');");
        return text == null ? "" : text.toString();
    }

    public String waitForGlobalMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(GLOBAL_MESSAGE)).getText();
    }

    /** Ô lỗi dưới từng trường: fullname, username, phone, password, confirmPassword. */
    public boolean fieldErrorShown(String field) {
        return driver.findElement(By.id("err-" + field)).isDisplayed();
    }

    public String fieldErrorText(String field) {
        return driver.findElement(By.id("err-" + field)).getText();
    }

    private void type(By locator, String value) {
        WebElement el = driver.findElement(locator);
        el.clear();
        el.sendKeys(value);
    }
}
