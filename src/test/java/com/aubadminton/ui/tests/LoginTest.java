package com.aubadminton.ui.tests;

import com.aubadminton.ui.BaseUiTest;
import com.aubadminton.ui.pages.LoginPage;
import com.aubadminton.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Kich ban dang nhap: dang ky tai khoan moi qua UI roi dang nhap thanh cong (smoke),
 * va mot bo dang nhap sai lap qua @DataProvider (data-driven, cung thuoc smoke).
 * Khong dung mat khau thuc cua tai khoan 'admin' hat seed (khong biet plaintext);
 * cac ca sai chi can mat khau/username khong ton tai la du de kiem tra duong loi.
 */
public class LoginTest extends BaseUiTest {

    private String registeredUsername;
    private final String registeredPassword = "UiTest@12345";

    @Test(groups = "smoke", description = "Dang ky tai khoan moi qua UI roi dang nhap thanh cong")
    public void testRegisterThenLoginSuccess() {
        long suffix = System.currentTimeMillis() % 1_000_000L;
        registeredUsername = "ui_user_" + suffix;
        String phoneDigits = "3" + String.format("%08d", suffix % 100_000_000L);

        new RegisterPage(driver)
                .open(BASE_URL)
                .register("UI Test User", registeredUsername, phoneDigits, registeredPassword)
                .waitForRedirectToLogin();

        LoginPage loginPage = new LoginPage(driver).open(BASE_URL);
        loginPage.login(registeredUsername, registeredPassword);

        Assert.assertTrue(driver.getCurrentUrl().endsWith("index.html"),
                "Dang nhap hop le phai chuyen ve index.html, URL thuc te: " + driver.getCurrentUrl()
                        + "; loi UI: " + loginPage.globalErrorText());
    }

    @DataProvider(name = "invalidLoginAccounts")
    public Object[][] invalidLoginAccounts() {
        return new Object[][]{
                {"admin", "sai-mat-khau-chac-chan-khong-dung"},
                {"khong_ton_tai_" + System.currentTimeMillis(), "bat-ky-mat-khau"}
        };
    }

    @Test(groups = "smoke", dataProvider = "invalidLoginAccounts",
            description = "Dang nhap sai tai khoan hoac sai mat khau phai bao loi, khong chuyen trang")
    public void testLoginDataDrivenInvalid(String username, String password) {
        LoginPage loginPage = new LoginPage(driver).open(BASE_URL);
        loginPage.login(username, password);

        Assert.assertTrue(loginPage.isGlobalErrorDisplayed(),
                "Phai hien thong bao loi khi dang nhap sai voi username=" + username);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("login.html"),
                "Dang nhap sai khong duoc chuyen trang");
    }
}
