package com.aubadminton.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cho login.html. Locator lay tu id thuc trong src/main/resources/static/login.html. */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("loginBtn");
    private final By globalError = By.id("login-error-global");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        return this;
    }

    public void login(String username, String password) {
        WebElement user = wait.until(ExpectedConditions.elementToBeClickable(usernameInput));
        user.clear();
        user.sendKeys(username);
        driver.findElement(passwordInput).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/index.html")
                || d.getCurrentUrl().contains("/admin/dashboard.html")
                || d.findElements(globalError).stream().anyMatch(WebElement::isDisplayed));
    }

    public boolean isGlobalErrorDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(globalError)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String globalErrorText() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(globalError)).getText();
        } catch (TimeoutException e) {
            return "";
        }
    }
}
