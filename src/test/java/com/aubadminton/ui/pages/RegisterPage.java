package com.aubadminton.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object cho signup.html. Quoc gia mac dinh la Viet Nam (+84), nen so dien
 * thoai truyen vao phai la 9 chu so hop le theo regex phia client:
 * ^[35789]\d{8}$ (vi du "391234567").
 */
public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By fullnameInput = By.id("fullname");
    private final By usernameInput = By.id("username");
    private final By phoneInput = By.id("phone");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By signupButton = By.id("signupBtn");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/signup.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(fullnameInput));
        return this;
    }

    public RegisterPage register(String fullname, String username, String vietnamPhoneDigits, String password) {
        return register(fullname, username, vietnamPhoneDigits, password, password);
    }

    /** Dien form voi confirmPassword rieng (dung cho ca xac nhan mat khau khong khop) roi bam Dang Ky. */
    public RegisterPage register(String fullname, String username, String vietnamPhoneDigits,
                                 String password, String confirmPassword) {
        driver.findElement(fullnameInput).sendKeys(fullname);
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(phoneInput).sendKeys(vietnamPhoneDigits);
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(confirmPasswordInput).sendKeys(confirmPassword);
        wait.until(ExpectedConditions.elementToBeClickable(signupButton)).click();
        return this;
    }

    /** Doi cho loi validate phia client (id err-xxx) hien thi roi tra ve noi dung; "" neu khong hien. */
    public String errorTextOf(String fieldId) {
        By error = By.id("err-" + fieldId);
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(error)).getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** Dang ky thanh cong se redirect ve login.html sau ~1.5s (setTimeout phia client). */
    public void waitForRedirectToLogin() {
        wait.until(ExpectedConditions.urlContains("login.html"));
    }
}
