package com.aubadminton.ui.tests;

import com.aubadminton.ui.BaseUiTest;
import com.aubadminton.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Kich ban dang ky (signup.html): 1 ca thanh cong va 3 ca loi validate phia client
 * (so dien thoai sai dinh dang, mat khau ngan, xac nhan mat khau khong khop).
 * Cac ca loi bi chan truoc khi goi API nen khong tao du lieu trong database.
 */
public class RegisterTest extends BaseUiTest {

    private static final String VALID_PASSWORD = "UiTest@12345";

    private static String uniqueUsername() {
        return "ui_reg_" + (System.currentTimeMillis() % 1_000_000L);
    }

    /** So dien thoai hop le (^[35789]\d{8}$) nhung rieng cho tung lan chay, tranh bi server
     *  tu choi do trung so dien thoai da dang ky o lan chay truoc (khac voi username, so dien
     *  thoai truoc day bi hardcode "391234567" nen chi dang ky thanh cong duoc 1 lan duy nhat). */
    private static String uniquePhone() {
        return "3" + String.format("%08d", System.currentTimeMillis() % 100_000_000L);
    }

    @Test(groups = {"smoke", "regression"},
            description = "Dang ky voi du lieu hop le phai chuyen ve trang dang nhap")
    public void testRegisterSuccessRedirectsToLogin() {
        RegisterPage page = new RegisterPage(driver).open(BASE_URL);
        page.register("UI Register User", uniqueUsername(), uniquePhone(), VALID_PASSWORD);
        page.waitForRedirectToLogin();

        Assert.assertTrue(driver.getCurrentUrl().contains("login.html"),
                "Dang ky hop le phai chuyen ve login.html, URL thuc te: " + driver.getCurrentUrl());
    }

    @Test(groups = "regression",
            description = "So dien thoai Viet Nam sai dinh dang phai hien loi va khong chuyen trang")
    public void testRegisterInvalidPhoneShowsError() {
        RegisterPage page = new RegisterPage(driver).open(BASE_URL);
        page.register("UI Register User", uniqueUsername(), "123", VALID_PASSWORD);

        Assert.assertTrue(page.errorTextOf("phone").contains("không hợp lệ"),
                "Phai bao loi SDT khong hop le");
        Assert.assertTrue(driver.getCurrentUrl().contains("signup.html"),
                "Loi validate khong duoc chuyen trang");
    }

    @Test(groups = "regression",
            description = "Mat khau duoi 8 ky tu phai hien loi")
    public void testRegisterShortPasswordShowsError() {
        RegisterPage page = new RegisterPage(driver).open(BASE_URL);
        page.register("UI Register User", uniqueUsername(), "391234567", "Ab@1");

        Assert.assertTrue(page.errorTextOf("password").contains("ít nhất 8"),
                "Phai bao mat khau can it nhat 8 ky tu");
        Assert.assertTrue(driver.getCurrentUrl().contains("signup.html"));
    }

    @Test(groups = "regression",
            description = "Xac nhan mat khau khong khop phai hien loi")
    public void testRegisterConfirmPasswordMismatchShowsError() {
        RegisterPage page = new RegisterPage(driver).open(BASE_URL);
        page.register("UI Register User", uniqueUsername(), "391234567", VALID_PASSWORD, "Khac@12345");

        Assert.assertFalse(page.errorTextOf("confirmPassword").isEmpty(),
                "Phai hien loi xac nhan mat khau khong khop");
        Assert.assertTrue(driver.getCurrentUrl().contains("signup.html"));
    }
}
