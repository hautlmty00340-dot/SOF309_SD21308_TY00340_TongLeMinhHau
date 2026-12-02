package com.aubadminton.ui.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho login.html. */
public class LoginPage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("loginBtn");
    private static final By GLOBAL_ERROR = By.id("login-error-global");
    private static final By USERNAME_ERROR = By.id("err-username");
    private static final By PASSWORD_ERROR = By.id("err-password");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public LoginPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        Ui.click(driver, driver.findElement(SUBMIT));
    }

    /** Đăng nhập và chờ rời khỏi trang login (thành công). */
    public void loginSuccessfully(String username, String password) {
        login(username, password);
        wait.until(d -> !d.getCurrentUrl().contains("login.html"));
    }

    public String waitForGlobalError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(GLOBAL_ERROR)).getText();
    }

    public boolean usernameErrorShown() {
        return driver.findElement(USERNAME_ERROR).isDisplayed();
    }

    public boolean passwordErrorShown() {
        return driver.findElement(PASSWORD_ERROR).isDisplayed();
    }

    private void type(By locator, String value) {
        WebElement el = driver.findElement(locator);
        el.clear();
        el.sendKeys(value);
    }
}
